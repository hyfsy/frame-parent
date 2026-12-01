
package io.github.hyfsy.frame.message.rabbitmq;

import java.util.UUID;

import org.springframework.amqp.support.AmqpHeaders;

import io.github.hyfsy.frame.message.MessageBuilder;
import io.github.hyfsy.frame.message.MessageInterceptor;

public class MessageIdMessageInterceptor implements MessageInterceptor {

    @Override
    public void intercept(MessageBuilder builder) {
        Object header = builder.getHeader(AmqpHeaders.MESSAGE_ID);
        if (header == null) {
            builder.getHeaders().put(AmqpHeaders.MESSAGE_ID, UUID.randomUUID().toString());
        }
    }
}
