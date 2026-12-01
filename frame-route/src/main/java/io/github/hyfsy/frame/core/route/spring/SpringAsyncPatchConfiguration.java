package io.github.hyfsy.frame.core.route.spring;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.RouteRunnable;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskDecorator;
import org.springframework.scheduling.annotation.AsyncConfigurer;

@Configuration
@ConditionalOnClass(AsyncConfigurer.class)
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".spring.async-patch.enabled", havingValue = "true", matchIfMissing = true)
public class SpringAsyncPatchConfiguration {

    public static final String TASK_DECORATOR_NAME = "taskDecorator";

    @Bean(name = TASK_DECORATOR_NAME)
    @ConditionalOnMissingBean(name = TASK_DECORATOR_NAME, value = AsyncConfigurer.class)
    public TaskDecorator taskDecorator() {
        return new TaskDecorator() {
            @Override
            public Runnable decorate(Runnable runnable) {
                return RouteRunnable.of(runnable);
            }
        };
    }

}
