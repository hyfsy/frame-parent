
package io.github.hyfsy.frame.message.rocketmq;

import org.apache.rocketmq.spring.autoconfigure.RocketMQListenerConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import io.github.hyfsy.frame.message.rocketmq.copy.ListenerContainerConfiguration;
import io.github.hyfsy.frame.message.rocketmq.copy.SimplifiedRocketMQMessageListenerBeanPostProcessor;
import org.springframework.context.annotation.Role;

/**
 * 简化rocketmq的监听器使用
 */
@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(RocketMQTemplate.class)
@Import(ListenerContainerConfiguration.class)
@AutoConfigureBefore(RocketMQListenerConfiguration.class)
public class SimplifiedMessageListenerConfiguration {

    public static final String ROCKET_MQ_MESSAGE_LISTENER_BEAN_POST_PROCESSOR_NAME =
        "org.apache.rocketmq.spring.annotation.RocketMQMessageListenerBeanPostProcessor";

    // see RocketMQListenerConfiguration
    @Bean(ROCKET_MQ_MESSAGE_LISTENER_BEAN_POST_PROCESSOR_NAME)
    @ConditionalOnMissingBean(name = ROCKET_MQ_MESSAGE_LISTENER_BEAN_POST_PROCESSOR_NAME)
    public SimplifiedRocketMQMessageListenerBeanPostProcessor simplifiedRocketMQMessageListenerBeanPostProcessor() {
        return new SimplifiedRocketMQMessageListenerBeanPostProcessor();
    }

}
