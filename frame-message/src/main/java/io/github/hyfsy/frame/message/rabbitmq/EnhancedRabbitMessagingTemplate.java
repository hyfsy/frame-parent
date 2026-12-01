
package io.github.hyfsy.frame.message.rabbitmq;

import java.util.Map;

import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitMessagingTemplate;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.converter.MessageConversionException;

/**
 * 添加cd的功能
 */
public class EnhancedRabbitMessagingTemplate extends RabbitMessagingTemplate {

    public EnhancedRabbitMessagingTemplate(RabbitTemplate rabbitTemplate) {
        super(rabbitTemplate);
    }

    public void convertAndSend(String exchange, String routingKey, Object payload, Map<String, Object> headers,
        CorrelationData cd) throws MessagingException {
        Message<?> message = doConvert(payload, headers, null);
        doSend(exchange, routingKey, message, cd);
    }

    protected void doSend(String exchange, String routingKey, Message<?> message, CorrelationData cd) {
        try {
            getRabbitTemplate().send(exchange, routingKey, createMessage(message), cd);
        } catch (RuntimeException ex) {
            throw convertAmqpException(ex);
        }
    }

    private org.springframework.amqp.core.Message createMessage(Message<?> message) {
        try {
            return getAmqpMessageConverter().toMessage(message, new MessageProperties());
        } catch (org.springframework.amqp.support.converter.MessageConversionException ex) {
            throw new MessageConversionException("Could not convert '" + message + "'", ex);
        }
    }
}
