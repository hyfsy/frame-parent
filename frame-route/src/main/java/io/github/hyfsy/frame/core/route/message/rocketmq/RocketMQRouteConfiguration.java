
package io.github.hyfsy.frame.core.route.message.rocketmq;

import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import io.github.hyfsy.frame.core.route.message.rocketmq.simplified.SimplifiedRocketMQRouteConfiguration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(RocketMQTemplate.class)
// 自己的扩展也支持
@Import(SimplifiedRocketMQRouteConfiguration.class)
@AutoConfigureBefore(RocketMQAutoConfiguration.class)
public class RocketMQRouteConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RocketMQDomainModelPostProcessor rocketMQDomainModelPostProcessor() {
        return new RocketMQDomainModelPostProcessor();
    }

    @Bean
    @ConditionalOnMissingBean
    public RocketMQHookInjector rocketMQHookInjector() {
        return new RocketMQHookInjector();
    }

    @Bean
    @ConditionalOnMissingBean
    public RocketMQPushConsumerRouteWrapper rocketMQPushConsumerRouteWrapper() {
        return new RocketMQPushConsumerRouteWrapper();
    }

    @Bean
    @ConditionalOnMissingBean
    public RouteSendMessageHook routeSendMessageHook() {
        return new RouteSendMessageHook();
    }

}
