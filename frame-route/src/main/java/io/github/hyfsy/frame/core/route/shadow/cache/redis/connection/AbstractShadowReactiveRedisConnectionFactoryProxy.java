package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import org.springframework.data.redis.connection.ReactiveRedisClusterConnection;
import org.springframework.data.redis.connection.ReactiveRedisConnection;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.RedisConnectionFactory;

public abstract class AbstractShadowReactiveRedisConnectionFactoryProxy<T extends RedisConnectionFactory & ReactiveRedisConnectionFactory> extends AbstractShadowRedisConnectionFactoryProxy<T> implements ShadowReactiveRedisConnectionFactoryProxy {

    public AbstractShadowReactiveRedisConnectionFactoryProxy(T redisConnectionFactory, ShadowRedisConfigs shadowRedisConfigs) {
        super(redisConnectionFactory, shadowRedisConfigs);
    }

    @Override
    public ReactiveRedisConnectionFactory getShadowReactiveRedisConnectionFactory() {
        return redisConnectionFactory;
    }

    @Override
    public ReactiveRedisConnection getReactiveConnection() {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return RedisShadowTable.createShadowConnectionProxy(getRedisConnectionFactory().getReactiveConnection());
        }
        return redisConnectionFactory.getReactiveConnection();
    }

    @Override
    public ReactiveRedisClusterConnection getReactiveClusterConnection() {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return RedisShadowTable.createShadowConnectionProxy(getRedisConnectionFactory().getReactiveClusterConnection());
        }
        return redisConnectionFactory.getReactiveClusterConnection();
    }
}
