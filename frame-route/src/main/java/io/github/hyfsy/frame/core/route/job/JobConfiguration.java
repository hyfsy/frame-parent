
package io.github.hyfsy.frame.core.route.job;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.job.xxl.XxlJobExecutorBeanPostProcessor;
import io.github.hyfsy.frame.core.route.job.print.PrintTaskSchedulerRouteConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.xxl.job.core.handler.IJobHandler;
import org.springframework.context.annotation.Import;

@Configuration
@Import(PrintTaskSchedulerRouteConfiguration.class)
public class JobConfiguration {

    @Configuration
    @ConditionalOnClass(IJobHandler.class)
    @ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".route.job.xxl.enabled", matchIfMissing = true)
    public static class XxlJobConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public XxlJobExecutorBeanPostProcessor xxlJobExecutorBeanPostProcessor() {
            return new XxlJobExecutorBeanPostProcessor();
        }
    }
}
