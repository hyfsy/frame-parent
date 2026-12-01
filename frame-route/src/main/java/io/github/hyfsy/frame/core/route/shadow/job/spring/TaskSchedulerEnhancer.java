package io.github.hyfsy.frame.core.route.shadow.job.spring;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import io.github.hyfsy.frame.core.route.shadow.job.ShadowJobConfigs;
import org.springframework.scheduling.TaskScheduler;

public class TaskSchedulerEnhancer {

    public static Enhance getEnhance(ShadowJobConfigs shadowJobConfigs) {
        return new Enhance()
                .addEnhanceClass(new EnhanceClass(TaskScheduler.class)
                        .addEnhanceMethod("schedule", new ScheduleEnhanceBehavior(shadowJobConfigs))
                        .addEnhanceMethod("scheduleAtFixedRate", new ScheduleEnhanceBehavior(shadowJobConfigs))
                        .addEnhanceMethod("scheduleWithFixedDelay", new ScheduleEnhanceBehavior(shadowJobConfigs))
                );
    }
}
