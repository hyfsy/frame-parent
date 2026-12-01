
package io.github.hyfsy.frame.message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class AbstractMQClient implements MQClient {

    private final String topic;
    private List<MessageInterceptor> messageInterceptors = new ArrayList<>();

    public AbstractMQClient(String topic) {
        this.topic = topic;
    }

    protected Message<?> buildMessage(String type, Object payload, Map<String, Object> headers) {
        beforeIntercept(type, payload);
        MessageBuilder builder = new MessageBuilder();
        builder.setTopic(topic);
        builder.setType(type);
        builder.setPayload(payload);
        builder.putHeaders(headers);
        intercept(builder);
        Message<?> message = builder.build();
        afterIntercept(message);
        return message;
    }

    protected void beforeIntercept(String type, Object payload) {
        for (MessageInterceptor interceptor : getMessageInterceptors()) {
            interceptor.beforeIntercept(type, payload);
        }
    }

    protected void intercept(MessageBuilder builder) {
        for (MessageInterceptor interceptor : getMessageInterceptors()) {
            interceptor.intercept(builder);
        }
    }

    protected void afterIntercept(Message<?> message) {
        for (MessageInterceptor interceptor : getMessageInterceptors()) {
            interceptor.afterIntercept(message);
        }
    }

    protected org.springframework.messaging.Message<?> convertSpringMessage(Message<?> message) {
        org.springframework.messaging.support.MessageBuilder<?> builder =
            org.springframework.messaging.support.MessageBuilder.withPayload(message.getPayload());
        message.getHeaders().forEach(builder::setHeader);
        return builder.build();
    }

    public String getTopic() {
        return topic;
    }

    public List<MessageInterceptor> getMessageInterceptors() {
        return messageInterceptors;
    }

    public void setMessageInterceptors(List<MessageInterceptor> messageInterceptors) {
        if (messageInterceptors == null) {
            this.messageInterceptors = new ArrayList<>();
        } else {
            this.messageInterceptors = messageInterceptors;
        }
    }
}
