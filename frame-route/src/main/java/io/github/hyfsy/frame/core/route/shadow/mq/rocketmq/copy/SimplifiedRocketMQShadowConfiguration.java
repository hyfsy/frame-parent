package io.github.hyfsy.frame.core.route.shadow.mq.rocketmq.copy;

import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(value = {RocketMQTemplate.class, DefaultRocketMQListenerContainer.class})
public class SimplifiedRocketMQShadowConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public ShadowMessageRocketMQListenerRegister shadowMessageRocketMQListenerRegister() {
        return new ShadowMessageRocketMQListenerRegister();
    }
}
