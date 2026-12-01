
package io.github.hyfsy.frame.message;

import java.util.Map;

/**
 * 不可变消息
 * 
 * @param <T> payload类型
 */
public class Message<T> {

    private final String topic;
    private final String type;
    private final T payload;
    private final Map<String, Object> headers;

    public Message(String topic, String type, T payload, Map<String, Object> headers) {
        this.topic = topic;
        this.type = type;
        this.payload = payload;
        this.headers = headers;
    }

    public String getTopic() {
        return topic;
    }

    public String getType() {
        return type;
    }

    public T getPayload() {
        return payload;
    }

    public Map<String, Object> getHeaders() {
        return headers;
    }

    public Object getHeader(String key) {
        return getHeaders().get(key);
    }

    public <V> V getHeader(String key, Class<V> clazz) {
        return clazz.cast(getHeader(key));
    }

    public MessageBuilder toBuilder() {
        return new MessageBuilder().setTopic(topic).setType(type).setPayload(payload).putHeaders(headers);
    }

    @Override
    public String toString() {
        return "Message{" + "topic='" + topic + '\'' + ", type='" + type + '\'' + ", headers=" + headers + ", payload="
            + payload + '}';
    }
}
