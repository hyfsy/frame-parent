package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

public interface ShadowRedisConnectionFactoryProxyFactory {

    // 使用Object类型，同时支持标准的和reactive的
    boolean support(Object redisConnectionFactory);

    ShadowRedisConnectionFactoryProxy create(Object redisConnectionFactory);

}
