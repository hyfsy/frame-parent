
package io.github.hyfsy.frame.message.config;

import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.MQClientWrapper;
import io.github.hyfsy.frame.message.listener.MQListenerRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.util.CollectionUtils;

import java.util.List;

@Configuration
@Import({MessageTransactionConfiguration.class, MessageExactlyOnceConfiguration.class})
public class MQConfiguration {

    public static final String DEFAULT_MQ_CLIENT_NAME = "mqClient";

    @Bean
    @ConditionalOnMissingBean
    public MQMessageListenerProcessor
        mqMessageListenerProcessor(@Autowired(required = false) MQListenerRegistry listenerRegistry) {
        return new MQMessageListenerProcessor(listenerRegistry);
    }

    // TODO AOP?
    @Bean
    @Primary
    @ConditionalOnBean(name = MQConfiguration.DEFAULT_MQ_CLIENT_NAME)
    public MQClient wrappedMQClient(@Qualifier(MQConfiguration.DEFAULT_MQ_CLIENT_NAME) MQClient mqClient,
                                    @Autowired(required = false) List<MQClientWrapper> mqClientWrappers) {
        if (!CollectionUtils.isEmpty(mqClientWrappers)) {
            for (MQClientWrapper mqClientWrapper : mqClientWrappers) {
                mqClient = mqClientWrapper.wrap(mqClient);
            }
        }
        return mqClient;
    }
}
