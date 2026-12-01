
package io.github.hyfsy.frame.core.route.governance.message.rocketmq.simplified;

import io.github.hyfsy.frame.core.route.governance.message.rocketmq.DynamicSelectorExpressionManipulator;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;

@Configuration
@ConditionalOnClass(value = {RocketMQTemplate.class, DefaultRocketMQListenerContainer.class})
public class SimplifiedRocketMQGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SimplifiedRocketMQConsumerReSubscriber simplifiedRocketMQConsumerReSubscriber(
        ObjectProvider<DynamicSelectorExpressionManipulator> dynamicSelectorExpressionManipulator) {
        return new SimplifiedRocketMQConsumerReSubscriber(dynamicSelectorExpressionManipulator);
    }
}