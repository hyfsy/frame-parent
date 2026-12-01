package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import org.springframework.data.redis.connection.RedisConnectionFactory;

public interface ShadowRedisConnectionFactoryProxy extends RedisConnectionFactory, AutoCloseable {

    RedisConnectionFactory getShadowRedisConnectionFactory();

}
