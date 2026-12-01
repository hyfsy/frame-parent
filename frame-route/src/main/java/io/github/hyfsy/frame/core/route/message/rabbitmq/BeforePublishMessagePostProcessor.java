
package io.github.hyfsy.frame.core.route.message.rabbitmq;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;

public interface BeforePublishMessagePostProcessor {

    Message postProcessMessage(Message message) throws AmqpException;

}
