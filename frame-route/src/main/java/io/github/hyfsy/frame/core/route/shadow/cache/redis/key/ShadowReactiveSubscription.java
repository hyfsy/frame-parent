package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import org.springframework.data.redis.connection.ReactiveSubscription;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.Set;

public class ShadowReactiveSubscription implements ReactiveSubscription {

    private final ReactiveSubscription reactiveSubscription;

    public ShadowReactiveSubscription(ReactiveSubscription reactiveSubscription) {
        this.reactiveSubscription = reactiveSubscription;
    }

    @Override
    public Mono<Void> subscribe(ByteBuffer... channels) {
        channels = (ByteBuffer[]) RedisShadowTable.shadow(channels);
        return reactiveSubscription.subscribe(channels);
    }

    @Override
    public Mono<Void> pSubscribe(ByteBuffer... patterns) {
        patterns = (ByteBuffer[]) RedisShadowTable.shadow(patterns);
        return reactiveSubscription.pSubscribe(patterns);
    }

    @Override
    public Mono<Void> unsubscribe() {
        return reactiveSubscription.unsubscribe();
    }

    @Override
    public Mono<Void> unsubscribe(ByteBuffer... channels) {
        channels = (ByteBuffer[]) RedisShadowTable.shadow(channels);
        return reactiveSubscription.unsubscribe(channels);
    }

    @Override
    public Mono<Void> pUnsubscribe() {
        return reactiveSubscription.pUnsubscribe();
    }

    @Override
    public Mono<Void> pUnsubscribe(ByteBuffer... patterns) {
        patterns = (ByteBuffer[]) RedisShadowTable.shadow(patterns);
        return reactiveSubscription.pUnsubscribe(patterns);
    }

    @Override
    public Set<ByteBuffer> getChannels() {
        Set<ByteBuffer> channels = reactiveSubscription.getChannels();
        channels = (Set<ByteBuffer>) RedisShadowTable.shadow(channels);
        return channels;
    }

    @Override
    public Set<ByteBuffer> getPatterns() {
        Set<ByteBuffer> patterns = reactiveSubscription.getPatterns();
        patterns = (Set<ByteBuffer>) RedisShadowTable.shadow(patterns);
        return patterns;
    }

    @Override
    public Flux<Message<ByteBuffer, ByteBuffer>> receive() {
        return reactiveSubscription.receive().map(m -> new ShadowReactiveSubscriptionMessage<ByteBuffer, ByteBuffer>(m));
    }

    @Override
    public Mono<Void> cancel() {
        return reactiveSubscription.cancel();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return reactiveSubscription.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reactiveSubscription);
    }
}
