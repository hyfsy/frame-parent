
package io.github.hyfsy.frame.core.route.governance.lossless.warmup;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.discovery.event.InstanceRegisteredEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ApplicationListener;
import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.discovery.MetadataKey;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConstants;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessState;
import io.github.hyfsy.frame.core.route.governance.lossless.event.WarmUpFinishedEvent;
import io.github.hyfsy.frame.core.route.governance.lossless.event.WarmUpStartedEvent;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class LosslessWarmupService
    implements ApplicationListener<InstanceRegisteredEvent<Object>>, ApplicationContextAware {

    private static final long CHECK_WARMUP_STARTED_INTERVAL = 1000L;

    @Autowired
    private LosslessConfig losslessConfig;
    @Autowired
    private GovernanceConfigRepository governanceConfigRepository;
    @Autowired
    private RequestContextProvider requestContextProvider;

    private final AtomicBoolean WARMUP_STARTED = new AtomicBoolean(false);

    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    // TODO 用第一次请求调用的时间，而非应用注册时间
    private volatile long startWarmupTime = -1;

    public void markStartWarmup() {
        if (startWarmupTime == -1) {
            URI uri = requestContextProvider.getURI();
            if (uri != null) {
                List<String> ignoredPaths = losslessConfig.getWarmup().getIgnoredPaths();
                if (CollectionUtils.isEmpty(ignoredPaths) || !ignoredPaths.contains(uri.getPath())) {
                    startWarmup();
                }
            }
        }
    }

    public long getStartWarmupTime() {
        return startWarmupTime;
    }

    @Override
    public void onApplicationEvent(InstanceRegisteredEvent<Object> event) {
        // addWarmedUpAwareHook();
        // addWarmedUpAwareHookV2();
    }

    private void startWarmup() {
        if (!WARMUP_STARTED.compareAndSet(false, true)) {
            return;
        }
        startWarmupTime = System.currentTimeMillis();
        addWarmedUpAwareHookV2();
        context.publishEvent(new WarmUpStartedEvent(this));
    }

    // 过滤处于预热中的服务，为空则不预热
    public List<Server> filterServers(String serviceId, List<Server> servers) {

        if (CollectionUtils.isEmpty(servers)) {
            return servers;
        }

        // 获取服务提供者侧的配置，非本服务配置
        LosslessConfig losslessConfig =
            GovernanceConfigHelper.getLosslessConfig(governanceConfigRepository.getGovernanceConfig(), serviceId);
        if (losslessConfig == null || !losslessConfig.isEnabled()) {
            return servers;
        }

        double slope = losslessConfig.getFuncType();
        long warmupTimeMillis = losslessConfig.getWarmupTime() * 1000L;

        List<Server> matchedServers = new ArrayList<>();
        long now = new Date().getTime();
        for (Server server : servers) {
            // TODO 用第一次接口调用的时间
            String t = server.getMetadata().get(MetadataKey.APP_REGISTER_TIMESTAMP);
            if (t == null) {
                matchedServers.add(server);
                continue;
            }

            long serverStartTime = Long.parseLong(t);
            long warmupIntervalMillis = now - serverStartTime;
            if (warmupIntervalMillis > warmupTimeMillis) {
                matchedServers.add(server);
                continue;
            }

            // 小流量预热方法通过在服务消费端根据各个服务提供者实例的启动时间计算权重，结合负载均衡算法
            // ，控制刚启动应用流量随启动时间逐渐递增到正常水平的这样一个过程，帮助刚启动运行的服务进行预热
            // 服务预热开启后，待预热的应用将在预热周期内通过小流量实现应用启动过程的预热初始化。

            // TODO 应在负载均衡侧根据权重实现，此处简易处理
            // TODO y = k * (x - startTime) / warmupTime
            // k 常量，一般为 weight

            // y = x ^ slope

            // y(ratio)
            // ^
            // | /(slope)
            // | /
            // | /
            // | /
            // |/
            // ——————————————>x(warmupInterval)

            // TODO 预热权重支持从服务元数据获取，非固定的100和warmupIntervalMillis
            // 预热权重：无需预热或已预热完毕
            double curRatio = Math.pow(warmupIntervalMillis, slope);
            double maxRatio = Math.pow(warmupTimeMillis, slope);
            double ratio = curRatio / maxRatio * 100;
            double hitRatio = ThreadLocalRandom.current().nextDouble(100D);
            if (ratio > hitRatio) {
                matchedServers.add(server);
            }
        }

        if (matchedServers.isEmpty()) { // 所有服务都是刚启动不久，此处就不进行预热的筛选操作
            return servers;
        }

        return matchedServers;
    }

    /**
     * TODO 新的预热算法，先放在这，这种的仅支持选择出一个实例，感觉有点受限，不过感觉这个更平滑
     *
     * @param runtime 注册到当前时间
     * @param warmUpTime 预热的时间
     * @param warmUpCurve 预热曲线
     * @param warmUpWeight 预热权重
     * @return 实例权重
     */
    private int calculateWeight(double runtime, double warmUpTime, int warmUpCurve, int warmUpWeight) {
        final int round = (int)Math.round(Math.pow(runtime / warmUpTime, warmUpCurve) * warmUpWeight);
        return round < 1 ? 1 : Math.min(round, warmUpWeight);
    }

    // TODO 等有空优化
    private boolean isWarmed(long registerTime, long warmUpTime) {
        return registerTime == 0L || System.currentTimeMillis() - registerTime > warmUpTime;
    }

    // TODO 等有空优化
    private Optional<Object> chooseServer(int totalWeight, int[] weights, List<?> serverList) {
        if (totalWeight <= 0) {
            return Optional.empty();
        }
        int position = new Random().nextInt(totalWeight);
        for (int i = 0; i < weights.length; i++) {
            position -= weights[i];
            if (position < 0) {
                return Optional.of(serverList.get(i));
            }
        }
        return Optional.empty();
    }

    @Deprecated
    private void addWarmedUpAwareHook() {
        if (!losslessConfig.isEnabled()) {
            return;
        }
        Thread t = new Thread(() -> {
            long waitWarmupTimeMillis = losslessConfig.getWarmupTime() * 1000L;
            while (waitWarmupTimeMillis > 0) {
                try {
                    Thread.sleep(waitWarmupTimeMillis);
                    LosslessState.markWarmedUp();
                    context.publishEvent(new WarmUpFinishedEvent(this));
                    break;
                } catch (InterruptedException e) {
                    Loggers.ROUTE.warn("warmed up thread had been interrupted");
                    Thread.currentThread().interrupt();
                    // 被中断了，这边稍稍睡眠就继续，把流程走完
                    waitWarmupTimeMillis = 100;
                    // break;
                }
            }
        }, LosslessConstants.WARMUP_THREAD_NAME);
        t.start();
    }

    private void addWarmedUpAwareHookV2() {
        if (!losslessConfig.isEnabled()) {
            return;
        }
        Thread t = new Thread(() -> {

            // check
            while (true) {
                try {
                    Thread.sleep(CHECK_WARMUP_STARTED_INTERVAL);
                    if (getStartWarmupTime() != -1) {
                        break;
                    }
                } catch (InterruptedException e) {
                    Loggers.ROUTE.warn("warmed up start check had been interrupted");
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            if (Thread.interrupted()) {
                return;
            }

            // mark
            long waitWarmupTimeMillis = losslessConfig.getWarmupTime() * 1000L;
            while (waitWarmupTimeMillis > 0) {
                try {
                    Thread.sleep(waitWarmupTimeMillis);
                    LosslessState.markWarmedUp();
                    context.publishEvent(new WarmUpFinishedEvent(LosslessWarmupService.this));
                    break;
                } catch (InterruptedException e) {
                    Loggers.ROUTE.warn("warmed up sleep thread had been interrupted");
                    Thread.currentThread().interrupt();
                    // 被中断了，这边稍稍睡眠就继续，把流程走完
                    waitWarmupTimeMillis = 100;
                    // break;
                }
            }
        }, LosslessConstants.WARMUP_THREAD_NAME);
        t.start();

    }
}
