
package io.github.hyfsy.frame.core.route.governance.message.rocketmq;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfig;
import io.github.hyfsy.frame.core.route.governance.message.rocketmq.simplified.SimplifiedRocketMQGovernanceConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.governance.message.MessageDynamicConditionMatcher;

@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".governance.rocketmq.enabled", matchIfMissing = true)
@ConditionalOnClass(RocketMQTemplate.class)
@Import(SimplifiedRocketMQGovernanceConfiguration.class)
public class RocketMQGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MessageFlowControlFilterMessageHook
        messageFlowControlFilterMessageHook(RocketMQMessageFlowManager messageFlowManager) {
        return new MessageFlowControlFilterMessageHook(messageFlowManager);
    }

    @Order(Ordered.HIGHEST_PRECEDENCE + 100)
    @Bean
    @ConditionalOnMissingBean
    public TagToExpressionManipulator tagToExpressionManipulator(RocketMQMessageFlowManager messageFlowManager) {
        return new TagToExpressionManipulator(messageFlowManager);
    }

    @Order(Ordered.HIGHEST_PRECEDENCE + 200)
    @Bean
    @ConditionalOnMissingBean
    public MessageFlowControlExpressionManipulator
        messageFlowControlExpressionManipulator(RocketMQMessageFlowManager messageFlowManager) {
        return new MessageFlowControlExpressionManipulator(messageFlowManager);
    }

    @Bean
    @ConditionalOnMissingBean
    public DynamicSelectorExpressionManipulator dynamicSelectorExpressionManipulator() {
        return new DynamicSelectorExpressionManipulator();
    }

    @Bean
    @ConditionalOnMissingBean
    public RocketMQConsumerReSubscriber rocketMQConsumerReSubscriber(
        ObjectProvider<DynamicSelectorExpressionManipulator> dynamicSelectorExpressionManipulator) {
        return new RocketMQConsumerReSubscriber(dynamicSelectorExpressionManipulator);
    }

    @Bean
    @ConditionalOnMissingBean
    public ConsumerGroupEnhancer consumerGroupEnhancer(ObjectProvider<ServiceMetadata> serviceMetadata,
        ObjectProvider<RocketMQMessageFlowManager> messageFlowManager) {
        return new ConsumerGroupEnhancer(serviceMetadata, messageFlowManager);
    }

    @Bean
    @ConditionalOnMissingBean
    public RocketMQMessageFlowManager rmqMessageFlowManager(ServiceMetadata serviceMetadata,
        MessageGrayConfig messageGrayConfig,
        @Autowired(required = false) MessageDynamicConditionMatcher messageDynamicConditionMatcher) {
        RocketMQMessageFlowManager rmqMessageFlowManager = new RocketMQMessageFlowManager(serviceMetadata);
        rmqMessageFlowManager.setMessageGrayConfig(messageGrayConfig);
        rmqMessageFlowManager.setMessageConditionMatcher(messageDynamicConditionMatcher);
        return rmqMessageFlowManager;
    }
}
