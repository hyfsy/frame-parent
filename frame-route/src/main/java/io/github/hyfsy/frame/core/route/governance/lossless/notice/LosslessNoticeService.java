
package io.github.hyfsy.frame.core.route.governance.lossless.notice;

import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.client.LosslessNoticeClient;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.cloud.commons.util.InetUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConstants;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;

public class LosslessNoticeService implements InitializingBean, DisposableBean {

    @Autowired
    private LosslessConfig losslessConfig;

    @Autowired(required = false)
    private Registration registration;

    @SpringApplicationName
    private String appName;
    // TODO default value dynamic
    @Value("${server.port:8080}")
    private int port;
    @Autowired
    private InetUtils inetUtils;

    @Autowired
    private ObjectProvider<ServerUpdater> serverUpdaterObjectProvider;
    @Autowired
    private GovernanceConfigRepository governanceConfigRepository;
    @Autowired
    private LosslessNoticeClient       losslessNoticeClient;

    private ThreadPoolExecutor blackEndpointExpireExecutor;
    private ScheduledExecutorService blackEndpointExpireScheduledExecutorService;

    // TODO 改为缓存，最大容量100，60秒过期？
    // 最近访问的consumer
    private final Set<String> noticeEndpoints = Collections.newSetFromMap(new ConcurrentHashMap<>());

    // 主动通知的provider
    private final Map<String, Long> blackEndpoints = new ConcurrentHashMap<>();

    @Override
    public void afterPropertiesSet() throws Exception {
        // blackEndpointExpireExecutor = new ThreadPoolExecutor(1, 1, 0L, TimeUnit.MILLISECONDS,
        //     new LinkedBlockingQueue<>(), new NamedThreadFactory("ENDPOINT_EXPIRE_TASK", 1));
        // blackEndpointExpireExecutor.submit(this::cleanExpiredBlackEndpointV2);
        blackEndpointExpireScheduledExecutorService = new ScheduledThreadPoolExecutor(1, new NamedThreadFactory("ENDPOINT_EXPIRE_TASK", 1));
        blackEndpointExpireScheduledExecutorService.scheduleWithFixedDelay(this::cleanExpiredBlackEndpoint, 5, 5, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() throws Exception {
        // if (blackEndpointExpireExecutor != null) {
        //     blackEndpointExpireExecutor.shutdown();
        // }
        if (blackEndpointExpireScheduledExecutorService != null) {
            blackEndpointExpireScheduledExecutorService.shutdown();
        }
    }

    public List<Server> filterServers(String serviceId, List<Server> servers) {
        if (!CollectionUtils.isEmpty(getBlackEndpoints())) {
            servers.removeIf(s -> isBlackEndpoint(s.getHost() + ":" + s.getPort()));
        }
        return servers;
    }

    public Set<String> getNoticeEndpoints() {
        return noticeEndpoints;
    }

    public void notifyEndpoint(BiConsumer<String, String> headerConsumer) {
        headerConsumer.accept(LosslessConstants.CONSUMER_ENDPOINT_HEADER, getServiceEndpoint());
        headerConsumer.accept(LosslessConstants.SECURE_HEADER, LosslessConstants.SECURE_HEADER_VALUE);
    }

    public boolean isEndpointNotice(Function<String, String> headerProvider) {
        String secureHeader = headerProvider.apply(LosslessConstants.SECURE_HEADER);
        return LosslessConstants.SECURE_HEADER_VALUE.equals(secureHeader);
    }

    public void handleEndpointNotice(Function<String, String> headerProvider,
        Supplier<String> defaultEndpointSupplier) {

        if (losslessConfig.isEnabled() && losslessConfig.isNotify()) {
            // 对于外部客户端，没有这个头，则无需添加
            String secureHeader = headerProvider.apply(LosslessConstants.SECURE_HEADER);
            if (!LosslessConstants.SECURE_HEADER_VALUE.equals(secureHeader)) {
                return;
            }
            String endpoint = headerProvider.apply(LosslessConstants.CONSUMER_ENDPOINT_HEADER);
            if (!StringUtils.hasText(endpoint)) {
                endpoint = defaultEndpointSupplier.get();
            }
            if (StringUtils.hasText(endpoint)) {
                noticeEndpoints.add(endpoint);
            }
        }
    }

    public Map<String, Long> getBlackEndpoints() {
        return blackEndpoints;
    }

    public boolean isBlackEndpoint(String endpoint) {
        if (!StringUtils.hasText(endpoint)) {
            return false;
        }
        return blackEndpoints.containsKey(endpoint);
    }

    // k8s 中容器的 terminationGracePeriodSeconds 参数值需要大于30，建议配置为90
    public void notifyTerminating(BiConsumer<String, String> headerConsumer) {
        if (losslessConfig.isEnabled() && LosslessState.isTerminating()) {
            headerConsumer.accept(LosslessConstants.GOAWAY_SERVICE_NAME_HEADER, getServiceId());
            headerConsumer.accept(LosslessConstants.GOAWAY_ENDPOINT_HEADER, getServiceEndpoint());
        }
    }

    public boolean isTerminatingNotice(Function<String, String> headerProvider) {
        String serviceName = headerProvider.apply(LosslessConstants.GOAWAY_SERVICE_NAME_HEADER);
        return StringUtils.hasText(serviceName);
    }

    public void handleTerminatingNotice(Function<String, String> headerProvider) {

        String serviceName = headerProvider.apply(LosslessConstants.GOAWAY_SERVICE_NAME_HEADER);
        if (!StringUtils.hasText(serviceName)) {
            return;
        }

        // 此处无需获取，有头就标记
        // // 获取服务提供者侧的配置，非本服务配置
        // LosslessConfig losslessConfig =
        // GovernanceConfigHelper.getLosslessConfig(governanceConfigRepository.getGovernanceConfig(), serviceName);
        // if (losslessConfig == null || !losslessConfig.isEnabled() || !losslessConfig.isNotice()) {
        // return;
        // }

        // 调用该接口的服务ip放到流量路由的黑名单中一段时间
        String endpoint = headerProvider.apply(LosslessConstants.GOAWAY_ENDPOINT_HEADER);
        markBlackEndpoint(endpoint);
        // 本地自动重新拉取最新的服务列表
        serverUpdaterObjectProvider.ifAvailable(serverUpdater -> serverUpdater.update(serviceName));
    }

    /**
     * 主动触发形式，相对于{@link #notifyTerminating}的被动触发，最终的实际处理逻辑还是在 {@link #handleTerminatingNotice}
     */
    public void notifyGoAway() {
        if (!losslessConfig.isEnabled() || !losslessConfig.isNotify()) {
            return;
        }

        // 这边没手动关闭，都是守护线程不影响
        ThreadPoolExecutor goawayNotifyExecutor =
            new ThreadPoolExecutor(10, 10, 1000L, TimeUnit.MILLISECONDS, new LinkedBlockingQueue<>(),
                new NamedThreadFactory(LosslessConstants.GOAWAY_NOTIFY_THREAD_NAME_PREFIX, 10));
        goawayNotifyExecutor.allowCoreThreadTimeOut(true);

        // TODO 是否while循环不断重复处理新的endpoint?
        Set<String> endpoints = new HashSet<>(getNoticeEndpoints());
        Set<String> notifiedEndpoints = new HashSet<>();
        // CountDownLatch notifyComplete = new CountDownLatch(endpoints.size());

        if (Loggers.ROUTE.isDebugEnabled()) {
            Loggers.ROUTE.debug("Wait notice endpoints size: " + endpoints.size());
        }

        for (String endpoint : endpoints) {
            goawayNotifyExecutor.execute(() -> {
                try {
                    MultiValueMap<String, String> headers = new LinkedMultiValueMap<>();
                    notifyTerminating(headers::add);
                    boolean success = losslessNoticeClient.goAway(losslessConfig.getNotice().getGoAwayProtocol() + "://"
                        + endpoint + LosslessConstants.ENDPOINT_GOAWAY, headers);
                    if (success) {
                        notifiedEndpoints.add(endpoint);
                    }
                } catch (Exception e) {
                    Loggers.ROUTE.error("Failed to notify go away, endpoint: {}", endpoint, e);
                } finally {
                    // notifyComplete.countDown();
                }
            });
        }

        // try {
        // notifyComplete.await(losslessConfig.getNotice().getWaitNotifyTime(), TimeUnit.SECONDS);
        // } catch (InterruptedException e) {
        // Loggers.ROUTE.error("Wait notify interrupted", e);
        // }
        //
        // // 处理完关闭，没处理完也关闭
        // goawayNotifyExecutor.shutdown();
        //
        // // 上面循环完后，还会存在一些未成功的调用端点
        // endpoints.removeAll(notifiedEndpoints);
        // if (!CollectionUtils.isEmpty(endpoints)) {
        // Loggers.ROUTE.warn("Remained notice endpoints: " + endpoints);
        // }

        // TODO 实际的主动通知应该主动通知注册中心下线当前服务，并刷新其他所有服务对于该服务的缓存，考虑该请求为第一次请求，而grace-shutdown已处理完毕的情况

    }

    private String getServiceId() {
        if (registration != null) {
            return registration.getServiceId();
        } else {
            return appName;
        }
    }

    private String getServiceEndpoint() {
        if (registration != null) {
            return registration.getHost() + ":" + registration.getPort();
        } else {
            return inetUtils.findFirstNonLoopbackHostInfo().getIpAddress() + ":" + port;
        }
    }

    public void markBlackEndpoint(String endpoint) {
        if (!StringUtils.hasText(endpoint)) {
            return;
        }
        blackEndpoints.put(endpoint, System.currentTimeMillis());
    }

    @Deprecated
    private void cleanExpiredBlackEndpointV2() {
        while (!Thread.currentThread().isInterrupted()) {
            // 配置动态
            try {
                // 这个方式，tomcat停止时会报错，线程资源释放异常，因为当前线程worker.lock()导致tryLock()失败，从而shutdown未被强制interrupt
                Thread.sleep(losslessConfig.getNotice().getBlackEndpointExpireTime() * 1000L);
            } catch (InterruptedException e) {
                if (Loggers.ROUTE.isDebugEnabled()) {
                    Loggers.ROUTE.debug("Clean expired black endpoint interrupted");
                }
                break;
            }
            cleanExpiredBlackEndpoint();
        }
    }

    private void cleanExpiredBlackEndpoint() {
        Map<String, Long> map = new HashMap<>(blackEndpoints);
        long currentTimeMillis = System.currentTimeMillis();
        long blackEndpointExpireTimeMillis = losslessConfig.getNotice().getBlackEndpointExpireTime() * 1000L;
        for (Map.Entry<String, Long> entry : map.entrySet()) {
            Long markBlackTime = entry.getValue();
            if (currentTimeMillis - markBlackTime >= blackEndpointExpireTimeMillis) {
                blackEndpoints.remove(entry.getKey(), entry.getValue());
            }
        }
    }
}
