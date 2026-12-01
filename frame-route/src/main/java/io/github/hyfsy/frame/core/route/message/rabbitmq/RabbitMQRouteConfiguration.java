
package io.github.hyfsy.frame.core.route.message.rabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.rabbitmq.client.Channel;

@Configuration
@ConditionalOnClass({RabbitTemplate.class, Channel.class})
public class RabbitMQRouteConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MessageListenerProxyPostProcessor messageListenerProxyPostProcessor() {
        return new MessageListenerProxyPostProcessor();
    }

    @Bean
    @ConditionalOnMissingBean
    public RouteMessageListenerProxy routeMessageListenerProxy() {
        return new RouteMessageListenerProxy();
    }

    @Bean
    @ConditionalOnMissingBean
    public RabbitTemplateBeanPostProcessor rabbitTemplateBeanPostProcessor() {
        return new RabbitTemplateBeanPostProcessor();
    }

    @Bean
    @ConditionalOnMissingBean
    public RouteBeforePublishMessagePostProcessor routeBeforePublishMessagePostProcessor() {
        return new RouteBeforePublishMessagePostProcessor();
    }
}
