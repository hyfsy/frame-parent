package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.lettuce;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import javax.annotation.Resource;

public class LettuceShadowRedisConnectionFactoryProxyFactory implements ShadowRedisConnectionFactoryProxyFactory {

    @Resource
    private ShadowRedisConfigs shadowRedisConfigs;

    @Override
    public boolean support(Object redisConnectionFactory) {
        return redisConnectionFactory instanceof LettuceConnectionFactory;
    }

    @Override
    public ShadowRedisConnectionFactoryProxy create(Object redisConnectionFactory) {
        return new LettuceShadowRedisConnectionFactoryProxy((LettuceConnectionFactory) redisConnectionFactory, shadowRedisConfigs);
    }
}
