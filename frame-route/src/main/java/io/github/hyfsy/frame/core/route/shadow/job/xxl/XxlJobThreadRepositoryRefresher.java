package io.github.hyfsy.frame.core.route.shadow.job.xxl;


import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfig;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import io.github.hyfsy.frame.common.reflect.Reflect;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.executor.XxlJobExecutor;
import com.xxl.job.core.handler.IJobHandler;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 提供指定影子job的注册、停止功能
 */
public class XxlJobThreadRepositoryRefresher implements InitializingBean, DisposableBean {

    public static final String TYPE = "xxl-job";

    private ShadowJobConfigs shadowJobConfigs;

    private final ScheduledThreadPoolExecutor scheduledThreadPoolExecutor =
            new ScheduledThreadPoolExecutor(1, new NamedThreadFactory("Shadow-Config-Xxl-Job-Refresher-", 1));

    public XxlJobThreadRepositoryRefresher(ShadowJobConfigs shadowJobConfigs) {
        this.shadowJobConfigs = shadowJobConfigs;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduledThreadPoolExecutor.scheduleWithFixedDelay(this::refresh, 5, 5, TimeUnit.SECONDS);
    }

    @Override
    public void destroy() throws Exception {
        scheduledThreadPoolExecutor.shutdown();
    }

    public void refresh() {
        if (!shadowJobConfigs.isEnabled()) {
            clearAllShadowHandler();
            return;
        }
        List<ShadowJobConfig> shadowJobConfigs = this.shadowJobConfigs.getShadowJobConfigs().stream()
                .filter(c -> TYPE.equals(c.getType())).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(shadowJobConfigs)) {
            clearAllShadowHandler();
            return;
        }
        Map<String, IJobHandler> jobHandlerRepository =
                Reflect.on(XxlJobExecutor.class).get("jobHandlerRepository");
        Set<String> addJobNames = new HashSet<>();
        Set<String> removeJobNames = new HashSet<>();
        for (ShadowJobConfig shadowJobConfig : shadowJobConfigs) {
            boolean enabled = shadowJobConfig.isEnabled();
            String name = shadowJobConfig.getName();
            String shadowName = ShadowConstants.addShadowPrefix(name);
            if (!enabled) {
                if (jobHandlerRepository.containsKey(shadowName)) {
                    removeJobNames.add(name);
                }
            } else {
                if (!jobHandlerRepository.containsKey(shadowName)) {
                    addJobNames.add(name);
                }
            }
        }

        List<String> enabledJobNames = shadowJobConfigs.stream().filter(ShadowJobConfig::isEnabled)
                .map(ShadowJobConfig::getName).collect(Collectors.toList());

        for (Map.Entry<String, IJobHandler> entry : jobHandlerRepository.entrySet()) {
            String key = entry.getKey();
            if (ShadowConstants.isShadowPrefix(key)) {
                String name = ShadowConstants.removeShadowPrefix(key);
                if (!enabledJobNames.contains(name)) {
                    removeJobNames.add(key);
                }
            }
        }

        for (String addJobName : addJobNames) {
            IJobHandler iJobHandler = jobHandlerRepository.get(addJobName);
            jobHandlerRepository.put(ShadowConstants.addShadowPrefix(addJobName),
                    new ShadowJobHandler(iJobHandler));
        }
        // 业务job停止，影子job同步停止的逻辑，由admin端手动停止
        for (String removeJobName : removeJobNames) {
            jobHandlerRepository.remove(ShadowConstants.addShadowPrefix(removeJobName));
        }
    }

    private void clearAllShadowHandler() {
        Map<String, IJobHandler> jobHandlerRepository =
                Reflect.on(XxlJobExecutor.class).get("jobHandlerRepository");
        List<String> removeJobNames = new ArrayList<>();
        for (Map.Entry<String, IJobHandler> entry : jobHandlerRepository.entrySet()) {
            if (ShadowConstants.isShadowPrefix(entry.getKey())) {
                removeJobNames.add(entry.getKey());
            }
        }
        for (String removeJobName : removeJobNames) {
            jobHandlerRepository.remove(removeJobName);
        }
    }

    private static class ShadowJobHandler extends IJobHandler {

        private final IJobHandler delegate;

        public ShadowJobHandler(IJobHandler delegate) {
            this.delegate = delegate;
        }

        // @Override
        public ReturnT<String> execute(String param) throws Exception {
            return Reflect.on(delegate).call("execute", param).get();
        }

        @Override
        public void execute() throws Exception {
            delegate.execute();
        }
    }
}
