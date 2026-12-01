package io.github.hyfsy.frame.core.route.shadow.job.spring;


import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import org.springframework.scheduling.Trigger;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.scheduling.support.PeriodicTrigger;

import java.util.concurrent.ScheduledFuture;

public class ScheduleEnhanceBehavior implements EnhanceBehavior {

    private ShadowJobConfigs shadowJobConfigs;

    public ScheduleEnhanceBehavior(ShadowJobConfigs shadowJobConfigs) {
        this.shadowJobConfigs = shadowJobConfigs;
    }

    @Override
    public Object invoke(Invocation invocation) throws Throwable {

        Object result = invocation.invoke();

        JobParam jobParam = createJobParam(invocation, (ScheduledFuture<?>) result);
        SpringShadowJobRefresher.addBusinessJob(jobParam);

        return result;
    }

    private JobParam createJobParam(Invocation invocation, ScheduledFuture<?> result) {
        Object[] args = invocation.getArgs();
        Runnable run = (Runnable) args[0];
        boolean isUserCustomTrigger = args[1] instanceof Trigger && !(args[1] instanceof CronTrigger)
                && !(args[1] instanceof PeriodicTrigger);
        return new JobParam(run, isUserCustomTrigger ? (Trigger) args[1] : null, result);
    }
}
