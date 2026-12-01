package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.redisson;

import javax.annotation.Resource;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxyFactory;
import org.redisson.spring.data.connection.RedissonConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxy;

public class RedissonShadowRedisConnectionFactoryProxyFactory implements ShadowRedisConnectionFactoryProxyFactory {

    @Resource
    private ShadowRedisConfigs shadowRedisConfigs;

    @Override
    public boolean support(Object redisConnectionFactory) {
        return redisConnectionFactory instanceof LettuceConnectionFactory;
    }

    @Override
    public ShadowRedisConnectionFactoryProxy create(Object redisConnectionFactory) {
        return new RedissonShadowRedisConnectionFactoryProxy((RedissonConnectionFactory) redisConnectionFactory, shadowRedisConfigs);
    }
}
