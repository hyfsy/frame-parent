package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import org.redisson.api.listener.MessageListener;

import java.util.Objects;

public class ShadowRedissonMessageListener<M> implements MessageListener<M> {

    private final MessageListener<M> messageListener;

    public ShadowRedissonMessageListener(MessageListener<M> messageListener) {
        this.messageListener = messageListener;
    }

    @Override
    public void onMessage(CharSequence channel, M msg) {
        channel = (CharSequence) RedissonShadowTable.shadow(channel);
        messageListener.onMessage(channel, msg);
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
