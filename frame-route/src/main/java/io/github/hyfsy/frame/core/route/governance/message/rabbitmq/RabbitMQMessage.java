
package io.github.hyfsy.frame.core.route.governance.message.rabbitmq;

import io.github.hyfsy.frame.core.route.governance.message.Message;

import java.util.Map;

public class RabbitMQMessage implements Message {

    private final org.springframework.amqp.core.Message message;

    public RabbitMQMessage(org.springframework.amqp.core.Message message) {
        this.message = message;
    }

    @Override
    public Map<String, String> getHeaders() {
        return (Map)message.getMessageProperties().getHeaders();
    }

    @Override
    public String getHeader(String key) {
        return String.valueOf(message.getMessageProperties().getHeaders().get(key));
    }

    @Override
    public Object payload() {
        return message.getBody();
    }
}
