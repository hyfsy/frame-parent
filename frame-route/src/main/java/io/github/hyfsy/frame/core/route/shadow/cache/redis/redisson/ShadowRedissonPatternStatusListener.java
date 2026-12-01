package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import org.redisson.api.listener.PatternStatusListener;

import java.util.Objects;

public class ShadowRedissonPatternStatusListener implements PatternStatusListener {

    private final PatternStatusListener patternStatusListener;

    public ShadowRedissonPatternStatusListener(PatternStatusListener patternStatusListener) {
        this.patternStatusListener = patternStatusListener;
    }

    @Override
    public void onPSubscribe(String pattern) {
        pattern = (String) RedissonShadowTable.shadow(pattern);
        patternStatusListener.onPSubscribe(pattern);
    }

    @Override
    public void onPUnsubscribe(String pattern) {
        pattern = (String) RedissonShadowTable.shadow(pattern);
        patternStatusListener.onPUnsubscribe(pattern);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return patternStatusListener.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(patternStatusListener);
    }
}
