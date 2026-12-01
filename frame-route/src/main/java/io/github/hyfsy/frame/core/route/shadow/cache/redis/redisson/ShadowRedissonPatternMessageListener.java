package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import org.redisson.api.listener.PatternMessageListener;

import java.util.Objects;

public class ShadowRedissonPatternMessageListener<M> implements PatternMessageListener<M> {

    private final PatternMessageListener<M> patternMessageListener;

    public ShadowRedissonPatternMessageListener(PatternMessageListener<M> patternMessageListener) {
        this.patternMessageListener = patternMessageListener;
    }

    @Override
    public void onMessage(CharSequence pattern, CharSequence channel, M msg) {
        pattern = (String) RedissonShadowTable.shadow(pattern);
        channel = (String) RedissonShadowTable.shadow(channel);
        patternMessageListener.onMessage(pattern, channel, msg);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return patternMessageListener.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patternMessageListener);
    }
}
