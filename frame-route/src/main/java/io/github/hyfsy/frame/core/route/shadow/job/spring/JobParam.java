package io.github.hyfsy.frame.core.route.shadow.job.spring;

import org.springframework.scheduling.Trigger;

import java.util.Objects;
import java.util.concurrent.ScheduledFuture;

public class JobParam {
    private Runnable runnable;
    private Trigger customTrigger;
    private ScheduledFuture<?> scheduledFuture;

    public JobParam(Runnable runnable, Trigger customTrigger, ScheduledFuture<?> scheduledFuture) {
        this.runnable = runnable;
        this.customTrigger = customTrigger;
        this.scheduledFuture = scheduledFuture;
    }

    public Runnable getRunnable() {
        return runnable;
    }

    public Trigger getCustomTrigger() {
        return customTrigger;
    }

    public ScheduledFuture<?> getScheduledFuture() {
        return scheduledFuture;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        JobParam jobParam = (JobParam) o;
        return Objects.equals(runnable, jobParam.runnable) && Objects.equals(customTrigger, jobParam.customTrigger);
    }

    @Override
    public int hashCode() {
        return Objects.hash(runnable, customTrigger);
    }
}
