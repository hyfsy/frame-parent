package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;

import java.util.Objects;

public class ShadowMessageListener implements MessageListener {

    private final MessageListener messageListener;

    public ShadowMessageListener(MessageListener messageListener) {
        this.messageListener = messageListener;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        message = new ShadowMessage(message);
        pattern = (byte[]) RedisShadowTable.shadow(pattern);
        messageListener.onMessage(message, pattern);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return messageListener.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(messageListener);
    }
}
