
package io.github.hyfsy.frame.core.route.message.rabbitmq;

import java.util.Map;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;

public class RouteBeforePublishMessagePostProcessor implements BeforePublishMessagePostProcessor {

    @Override
    public Message postProcessMessage(Message message) throws AmqpException {
        Map<String, Object> headers = message.getMessageProperties().getHeaders();
        RouteDataBinder.rebind(headers::put);
        return message;
    }
}
