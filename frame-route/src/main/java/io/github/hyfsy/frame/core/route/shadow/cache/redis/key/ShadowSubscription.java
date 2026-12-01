package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.RedisInvalidSubscriptionException;
import org.springframework.data.redis.connection.Subscription;

import java.util.Collection;
import java.util.Objects;

public class ShadowSubscription implements Subscription {

    private final Subscription subscription;

    public ShadowSubscription(Subscription subscription) {
        this.subscription = subscription;
    }

    @Override
    public void subscribe(byte[]... channels) throws RedisInvalidSubscriptionException {
        subscription.subscribe((byte[][]) RedisShadowTable.shadow(channels));
    }

    @Override
    public void pSubscribe(byte[]... patterns) throws RedisInvalidSubscriptionException {
        subscription.pSubscribe((byte[][]) RedisShadowTable.shadow(patterns));
    }

    @Override
    public void unsubscribe() {
        subscription.unsubscribe();
    }

    @Override
    public void unsubscribe(byte[]... channels) {
        channels = (byte[][]) RedisShadowTable.shadow(channels);
        subscription.unsubscribe(channels);
    }

    @Override
    public void pUnsubscribe() {
        subscription.pUnsubscribe();
    }

    @Override
    public void pUnsubscribe(byte[]... patterns) {
        patterns = (byte[][]) RedisShadowTable.shadow(patterns);
        subscription.pUnsubscribe(patterns);
    }

    @Override
    public Collection<byte[]> getChannels() {
        Collection<byte[]> channels = subscription.getChannels();
        channels = (Collection<byte[]>) RedisShadowTable.shadow(channels);
        return channels;
    }

    @Override
    public Collection<byte[]> getPatterns() {
        Collection<byte[]> patterns = subscription.getPatterns();
        patterns = (Collection<byte[]>) RedisShadowTable.shadow(patterns);
        return patterns;
    }

    @Override
    public MessageListener getListener() {
        return new ShadowMessageListener(subscription.getListener());
    }

    @Override
    public boolean isAlive() {
        return subscription.isAlive();
    }

    @Override
    public void close() {
        subscription.close();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return subscription.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subscription);
    }
}
