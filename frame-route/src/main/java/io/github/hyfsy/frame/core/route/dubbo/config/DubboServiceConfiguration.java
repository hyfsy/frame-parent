
package io.github.hyfsy.frame.core.route.dubbo.config;

import org.apache.dubbo.config.spring.ServiceBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

import io.github.hyfsy.frame.core.route.dubbo.DubboServiceBeanPostProcessor;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(ServiceBean.class)
public class DubboServiceConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public DubboServiceBeanPostProcessor dubboServiceBeanPostProcessor() {
        return new DubboServiceBeanPostProcessor();
    }
}
