
package io.github.hyfsy.frame.message;

import java.util.HashMap;
import java.util.Map;

public class MessageBuilder {

    public static final String TOPIC = "topic";
    public static final String TYPE = "type";

    private String topic;
    private String type;
    private Object payload;
    private final Map<String, Object> headers = new HashMap<>();

    public static MessageBuilder of(String topic) {
        MessageBuilder mb = new MessageBuilder();
        mb.setTopic(topic);
        return mb;
    }

    public String getTopic() {
        return topic;
    }

    public MessageBuilder setTopic(String topic) {
        this.topic = topic;
        return this;
    }

    public String getType() {
        return type;
    }

    public MessageBuilder setType(String type) {
        this.type = type;
        return this;
    }

    public Object getPayload() {
        return payload;
    }

    public MessageBuilder setPayload(Object payload) {
        this.payload = payload;
        return this;
    }

    public Map<String, Object> getHeaders() {
        return headers;
    }

    public MessageBuilder putHeader(String key, Object value) {
        getHeaders().put(key, value);
        return this;
    }

    public MessageBuilder putHeaders(Map<String, Object> headers) {
        if (headers != null) {
            getHeaders().putAll(headers);
        }
        return this;
    }

    public Object getHeader(String key) {
        return getHeaders().get(key);
    }

    public <T> T getHeader(String key, Class<T> clazz) {
        return clazz.cast(getHeaders().get(key));
    }

    public MessageBuilder removeHeader(String key) {
        getHeaders().remove(key);
        return this;
    }

    public Message<?> build() {
        if (topic == null) {
            throw new MessageException("topic is null");
        }
        if (type == null) {
            throw new MessageException("type is null");
        }
        if (payload == null) {
            throw new MessageException("payload is null");
        }
        return new Message<>(topic, type, payload, headers);
    }
}
