
package io.github.hyfsy.frame.core.route.governance.message.rabbitmq;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.governance.message.MessageDynamicConditionMatcher;
import com.rabbitmq.client.Channel;

@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".governance.rabbitmq.enabled", matchIfMissing = true)
@ConditionalOnClass({RabbitTemplate.class, Channel.class})
public class RabbitMQGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RabbitMQMessageFlowManager rabbitMQMessageFlowManager(ServiceMetadata serviceMetadata,
                                                                 MessageGrayConfig messageGrayConfig,
                                                                 @Autowired(required = false) MessageDynamicConditionMatcher messageDynamicConditionMatcher) {
        RabbitMQMessageFlowManager rmqMessageFlowManager = new RabbitMQMessageFlowManager(serviceMetadata);
        rmqMessageFlowManager.setMessageGrayConfig(messageGrayConfig);
        rmqMessageFlowManager.setMessageConditionMatcher(messageDynamicConditionMatcher);
        return rmqMessageFlowManager;
    }

    @Bean
    @ConditionalOnMissingBean
    public MessageRouteMessageListenerProxy
        messageRouteMessageListenerProxy(RabbitMQMessageFlowManager rabbitMQMessageFlowManager) {
        return new MessageRouteMessageListenerProxy(rabbitMQMessageFlowManager);
    }
}
