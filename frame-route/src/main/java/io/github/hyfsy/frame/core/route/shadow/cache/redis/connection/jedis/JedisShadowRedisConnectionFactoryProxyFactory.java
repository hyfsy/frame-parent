
package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.jedis;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConnectionFactoryProxyFactory;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;

import javax.annotation.Resource;

public class JedisShadowRedisConnectionFactoryProxyFactory implements ShadowRedisConnectionFactoryProxyFactory {

    @Resource
    private ShadowRedisConfigs shadowRedisConfigs;

    @Override
    public boolean support(Object redisConnectionFactory) {
        return redisConnectionFactory instanceof JedisConnectionFactory;
    }

    @Override
    public ShadowRedisConnectionFactoryProxy create(Object redisConnectionFactory) {
        return new JedisShadowRedisConnectionFactoryProxy((JedisConnectionFactory) redisConnectionFactory, shadowRedisConfigs);
    }
}
