package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import org.redisson.api.listener.StatusListener;

import java.util.Objects;

public class ShadowRedissonStatusListener implements StatusListener {

    private final StatusListener statusListener;

    public ShadowRedissonStatusListener(StatusListener statusListener) {
        this.statusListener = statusListener;
    }

    @Override
    public void onSubscribe(String channel) {
        channel = (String) RedissonShadowTable.shadow(channel);
        statusListener.onSubscribe(channel);
    }

    @Override
    public void onUnsubscribe(String channel) {
        channel = (String) RedissonShadowTable.shadow(channel);
        statusListener.onUnsubscribe(channel);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return statusListener.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(statusListener);
    }
}
