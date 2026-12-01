package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;

public interface ShadowReactiveRedisConnectionFactoryProxy extends ReactiveRedisConnectionFactory, AutoCloseable {

    ReactiveRedisConnectionFactory getShadowReactiveRedisConnectionFactory();

}
