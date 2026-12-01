
package io.github.hyfsy.frame.core.route.shadow.cache.redis;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.jedis.JedisShadowRedisConnectionFactoryProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.lettuce.LettuceShadowRedisConnectionFactoryProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.redisson.RedissonShadowRedisConnectionFactoryProxyFactory;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTableSetter;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson.RedissonClientEnhancer;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.lettuce.core.RedisClient;
import org.redisson.api.RedissonClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.RedisTemplate;
import redis.clients.jedis.Jedis;

@Configuration
@ConditionalOnClass(RedisTemplate.class)
public class RedisCacheShadowConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ShadowRedisConfigsProxy shadowRedisConfigsProxy(@SpringApplicationName String appName,
        GovernanceConfigRepository governanceConfigRepository) {
        return new ShadowRedisConfigsProxy(appName, governanceConfigRepository);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisConnectionFactoryEnhanceBehavior redisConnectionFactoryEnhanceBehavior() {
        return new RedisConnectionFactoryEnhanceBehavior();
    }

    @Bean
    public Enhance redisConnectionFactoryEnhance(RedisConnectionFactoryEnhanceBehavior redisConnectionFactoryEnhanceBehavior) {
        return RedisConnectionFactoryEnhancer.getEnhance(redisConnectionFactoryEnhanceBehavior);
    }

    @Bean
    @ConditionalOnMissingBean
    public RedisShadowTableSetter redisShadowTableSetter() {
        return new RedisShadowTableSetter();
    }

    @Configuration
    @ConditionalOnClass(Jedis.class)
    public static class JedisShadowConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public JedisShadowRedisConnectionFactoryProxyFactory jedisShadowRedisConnectionFactoryProxyFactory() {
            return new JedisShadowRedisConnectionFactoryProxyFactory();
        }

    }

    @Configuration
    @ConditionalOnClass(RedisClient.class)
    public static class LettuceShadowConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LettuceShadowRedisConnectionFactoryProxyFactory lettuceShadowRedisConnectionFactoryProxyFactory() {
            return new LettuceShadowRedisConnectionFactoryProxyFactory();
        }

    }

    @Configuration
    @ConditionalOnClass(RedissonClient.class)
    public static class RedissonShadowConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public RedissonShadowRedisConnectionFactoryProxyFactory redissonShadowRedisConnectionFactoryProxyFactory() {
            return new RedissonShadowRedisConnectionFactoryProxyFactory();
        }

        @Bean
        public Enhance RedissonClientEnhance(ShadowRedisConfigs shadowRedisConfigs) {
            return RedissonClientEnhancer.getEnhance(shadowRedisConfigs);
        }

        // @Bean
        // public RedissonLogPatch redissonLogPatch() {
        //     return new RedissonLogPatch();
        // }

    }
}
