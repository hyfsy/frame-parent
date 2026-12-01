
package io.github.hyfsy.frame.core.route.message.rocketmq.simplified;

import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(value = {RocketMQTemplate.class, DefaultRocketMQListenerContainer.class})
@AutoConfigureBefore(RocketMQAutoConfiguration.class)
public class SimplifiedRocketMQRouteConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SimplifiedRocketMQInjector simplifiedRocketMQInjector() {
        return new SimplifiedRocketMQInjector();
    }

    @Bean
    @ConditionalOnMissingBean
    public SimplifiedRocketMQPushConsumerRouteWrapper simplifiedRocketMQPushConsumerRouteWrapper() {
        return new SimplifiedRocketMQPushConsumerRouteWrapper();
    }
}