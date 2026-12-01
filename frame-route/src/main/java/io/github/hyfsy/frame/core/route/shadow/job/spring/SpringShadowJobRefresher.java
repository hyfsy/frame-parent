package io.github.hyfsy.frame.core.route.shadow.job.spring;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfig;
import io.github.hyfsy.frame.core.route.spring.ProxyUtils;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.scheduling.support.ScheduledMethodRunnable;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.*;
import java.util.stream.Collectors;

public class SpringShadowJobRefresher implements InitializingBean, DisposableBean {

    public static final String TYPE = "spring-job";

    // 动态检测job的启动、停止，需要保留原始和影子job的缓存
    private static Set<JobParam> businessJobMap = new CopyOnWriteArraySet<>();
    private static Map<String, ShadowJobParam> shadowJobMap = new ConcurrentHashMap<>();

    private final ScheduledThreadPoolExecutor scheduledThreadPoolExecutor =
            new ScheduledThreadPoolExecutor(1, new NamedThreadFactory("Shadow-Config-Spring-Job-Refresher-", 1));

    private ShadowJobConfigs shadowJobConfigs;

    @Resource
    private ObjectProvider<TaskScheduler> taskSchedulerObjectProvider;

    private TaskScheduler taskScheduler;

    public SpringShadowJobRefresher(ShadowJobConfigs shadowJobConfigs) {
        this.shadowJobConfigs = shadowJobConfigs;
    }

    public static void addBusinessJob(JobParam jobParam) {
        if (jobParam.getRunnable() instanceof ShadowRunnable) {
            return;
        }
        businessJobMap.add(jobParam);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        scheduledThreadPoolExecutor.scheduleWithFixedDelay(this::refresh, 5, 5, TimeUnit.SECONDS);
        taskScheduler = taskSchedulerObjectProvider.getIfAvailable();
    }

    @Override
    public void destroy() throws Exception {
        scheduledThreadPoolExecutor.shutdown();
        for (Map.Entry<String, ShadowJobParam> entry : shadowJobMap.entrySet()) {
            entry.getValue().getScheduledFuture().cancel(true);
        }
        shadowJobMap.clear();
    }

    public void refresh() {

        if (taskScheduler == null) {
            return;
        }

        boolean isDisabled = !shadowJobConfigs.isEnabled();

        for (ShadowJobConfig shadowJobConfig : getShadowJobConfigs(shadowJobConfigs)) {
            String name = shadowJobConfig.getName();
            if (isDisabled || !shadowJobConfig.isEnabled()) {
                if (shadowJobMap.containsKey(name)) {
                    shadowJobMap.get(name).getScheduledFuture().cancel(true);
                    shadowJobMap.remove(name);
                }
            }
        }

        // 周期性任务，用户一般也不会自己手动关闭，所以这边不考虑业务任务关闭，影子任务同步关闭的情况
        for (JobParam jobParam : businessJobMap) {
            ScheduledFuture<?> scheduledFuture = jobParam.getScheduledFuture();
            if (scheduledFuture.isDone()) {
                businessJobMap.remove(jobParam);
                for (Map.Entry<String, ShadowJobParam> entry : shadowJobMap.entrySet()) {
                    if (entry.getValue().getJobParam() == jobParam) {
                        entry.getValue().getScheduledFuture().cancel(true);
                        shadowJobMap.remove(entry.getKey());
                        break;
                    }
                }
            }
        }

        if (isDisabled) {
            return;
        }

        for (JobParam jobParam : businessJobMap) {
            register(jobParam);
        }
    }

    private void register(JobParam jobParam) {
        Runnable run = jobParam.getRunnable();

        String key = getKey(run);

        ShadowJobConfig shadowJobConfig = matchConfig(shadowJobConfigs, key, true);
        if (shadowJobConfig != null) {

            if (!shadowJobMap.containsKey(key)) {

                ScheduledFuture<?> scheduledFuture;
                Runnable shadowRunnable = wrapShadowRunnable(run);

                if (jobParam.getCustomTrigger() != null) {
                    scheduledFuture = taskScheduler.schedule(shadowRunnable, jobParam.getCustomTrigger());
                }
                else {
                    if (shadowJobConfig.getCron() != null && !shadowJobConfig.getCron().isEmpty()) {
                        scheduledFuture = taskScheduler.schedule(shadowRunnable, new CronTrigger(shadowJobConfig.getCron()));
                    }
                    else if (shadowJobConfig.getFixRate() != null) {
                        Long initialDelay = shadowJobConfig.getInitialDelay();
                        if (initialDelay == null) {
                            scheduledFuture = taskScheduler.scheduleAtFixedRate(shadowRunnable, shadowJobConfig.getFixRate());
                        }
                        else {
                            long startTime = System.currentTimeMillis() + initialDelay;
                            scheduledFuture = taskScheduler.scheduleAtFixedRate(shadowRunnable, new Date(startTime), shadowJobConfig.getFixRate());
                        }
                    }
                    else if (shadowJobConfig.getFixDelay() != null) {
                        Long initialDelay = shadowJobConfig.getInitialDelay();
                        if (initialDelay == null) {
                            scheduledFuture = taskScheduler.scheduleWithFixedDelay(shadowRunnable, shadowJobConfig.getFixDelay());
                        }
                        else {
                            long startTime = System.currentTimeMillis() + initialDelay;
                            scheduledFuture = taskScheduler.scheduleWithFixedDelay(shadowRunnable, new Date(startTime), shadowJobConfig.getFixDelay());
                        }
                    }
                    else {
                        throw new IllegalArgumentException("cron or fixRate or fixDelay is null");
                    }
                }
                ShadowJobParam shadowJobParam = new ShadowJobParam(key, scheduledFuture, jobParam);
                shadowJobMap.put(shadowJobConfig.getName(), shadowJobParam);
            }
        }

    }

    private String getKey(Runnable run) {
        boolean exactly = run instanceof ScheduledMethodRunnable;
        String key;
        if (exactly) {
            ScheduledMethodRunnable runnable = (ScheduledMethodRunnable) run;
            String className = ProxyUtils.getTargetClass(runnable.getTarget()).getName();
            String methodName = runnable.getMethod().getName();
            key = className + "#" + methodName;
        }
        else {
            // 用户自定义的情况
            key = run.getClass().getName();
        }
        return key;
    }

    private static List<ShadowJobConfig> getShadowJobConfigs(ShadowJobConfigs shadowJobConfigs) {
        return shadowJobConfigs.getShadowJobConfigs().stream()
                .filter(c -> TYPE.equals(c.getType())).collect(Collectors.toList());
    }

    private static ShadowJobConfig matchConfig(ShadowJobConfigs shadowJobConfigs, String key, boolean exactly) {
        for (ShadowJobConfig shadowJobConfig : getShadowJobConfigs(shadowJobConfigs)) {
            if (!shadowJobConfig.isEnabled()) {
                continue;
            }
            String name = shadowJobConfig.getName();
            if (exactly) {
                if (name.equals(key)) {
                    return shadowJobConfig;
                }
            }
            else {
                if (key.startsWith(name)) {
                    return shadowJobConfig;
                }
            }
        }
        return null;
    }

    private Runnable wrapShadowRunnable(Runnable runnable) {
        return new ShadowRunnable(runnable);
    }

    private static class ShadowRunnable implements Runnable {
        private Runnable delegate;

        public ShadowRunnable(Runnable delegate) {
            this.delegate = delegate;
        }

        @Override
        public void run() {
            delegate.run();
        }
    }

    private static class ShadowJobParam {
        private String key;
        private ScheduledFuture<?> scheduledFuture;
        private JobParam jobParam;
        public ShadowJobParam(String key, ScheduledFuture<?> scheduledFuture, JobParam jobParam) {
            this.key = key;
            this.scheduledFuture = scheduledFuture;
            this.jobParam = jobParam;
        }

        public String getKey() {
            return key;
        }

        public ScheduledFuture<?> getScheduledFuture() {
            return scheduledFuture;
        }

        public JobParam getJobParam() {
            return jobParam;
        }
    }
}
