
package io.github.hyfsy.frame.core.route.shadow.mq.rabbitmq;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.common.enhance.EnhanceClass;
import com.rabbitmq.client.Channel;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass({RabbitTemplate.class, Channel.class})
public class RabbitMQShadowConfiguration {

    @Bean
    public Enhance RabbitMQShadowEnhance() {
        Enhance enhance = new Enhance();
        for (EnhanceClass enhanceClass : RabbitTemplateEnhancer.getEnhance().getEnhanceClasses()) {
            enhance.addEnhanceClass(enhanceClass);
        }
        for (EnhanceClass enhanceClass : RabbitMessagingTemplateEnhancer.getEnhance().getEnhanceClasses()) {
            enhance.addEnhanceClass(enhanceClass);
        }
        return enhance;
    }

}
