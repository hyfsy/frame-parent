package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import org.springframework.data.redis.connection.ReactiveSubscription;

import java.util.Objects;

public class ShadowReactiveSubscriptionMessage<C, M> implements ReactiveSubscription.Message<C, M> {

    private final ReactiveSubscription.Message<C, M> message;

    public ShadowReactiveSubscriptionMessage(ReactiveSubscription.Message<C, M> message) {
        this.message = message;
    }

    @Override
    public C getChannel() {
        C channel = message.getChannel();
        channel = (C) RedisShadowTable.shadow(channel);
        return channel;
    }

    @Override
    public M getMessage() {
        return message.getMessage();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return message.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(message);
    }
}
