
package io.github.hyfsy.frame.message.rocketmq;

import java.util.List;

import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import org.apache.rocketmq.spring.autoconfigure.RocketMQAutoConfiguration;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.apache.rocketmq.spring.support.RocketMQMessageConverter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.MessageInterceptor;
import io.github.hyfsy.frame.message.config.MQConfiguration;

@Configuration
@ConditionalOnClass(RocketMQTemplate.class)
@AutoConfigureBefore({RocketMQAutoConfiguration.class, MQConfiguration.class})
@Import(SimplifiedMessageListenerConfiguration.class)
public class RocketMQConfiguration {

    @SpringApplicationName
    private String topic;

    @Bean(MQConfiguration.DEFAULT_MQ_CLIENT_NAME)
    @ConditionalOnMissingBean(name = MQConfiguration.DEFAULT_MQ_CLIENT_NAME)
    public MQClient mqClient(RocketMQTemplate rocketMQTemplate,
        @Autowired(required = false) List<MessageInterceptor> messageInterceptors) {
        RocketMQClient mqClient = new RocketMQClient(topic, rocketMQTemplate);
        mqClient.setMessageInterceptors(messageInterceptors);
        return mqClient;
    }

    @Bean
    @ConditionalOnMissingBean
    public DefaultRocketMQLocalTransactionListener defaultRocketMQLocalTransactionListener(
            MessageTransactionProcessorRegistry registry, RocketMQMessageConverter rocketMQMessageConverter) {
        return new DefaultRocketMQLocalTransactionListener(registry, rocketMQMessageConverter.getMessageConverter());
    }

}
