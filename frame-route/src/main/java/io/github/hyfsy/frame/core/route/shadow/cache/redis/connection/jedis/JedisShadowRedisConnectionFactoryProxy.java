package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.jedis;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.AbstractShadowRedisConnectionFactoryProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.SpringRedisConfigurationCopier;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.connection.jedis.JedisClientConfiguration;
import org.springframework.data.redis.connection.jedis.JedisConnectionFactory;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocketFactory;
import java.time.Duration;
import java.util.*;

public class JedisShadowRedisConnectionFactoryProxy extends AbstractShadowRedisConnectionFactoryProxy<JedisConnectionFactory> {

    private final SpringRedisConfigurationCopier springRedisConfigurationCopier;

    public JedisShadowRedisConnectionFactoryProxy(JedisConnectionFactory redisConnectionFactory, ShadowRedisConfigs shadowRedisConfigs) {
        super(redisConnectionFactory, shadowRedisConfigs);
        this.springRedisConfigurationCopier = new SpringRedisConfigurationCopier(shadowRedisConfigs);
    }

    @Override
    protected JedisConnectionFactory createShadowRedisConnectionFactory(JedisConnectionFactory jedisConnectionFactory) {
        boolean isCluster = jedisConnectionFactory.isRedisClusterAware();
        boolean isSentinel = jedisConnectionFactory.isRedisSentinelAware();
        JedisClientConfiguration shadowClientConfiguration = new ShadowJedisClientConfiguration(jedisConnectionFactory.getClientConfiguration());

        JedisConnectionFactory shadowJedisConnectionFactory;

        if (isCluster) {
            RedisClusterConfiguration clusterConfiguration = jedisConnectionFactory.getClusterConfiguration();
            RedisClusterConfiguration shadowClusterConfiguration = springRedisConfigurationCopier.copyRedisClusterConfiguration(clusterConfiguration);
            shadowJedisConnectionFactory = new JedisConnectionFactory(shadowClusterConfiguration, shadowClientConfiguration);
        }
        else if (isSentinel) {
            RedisSentinelConfiguration sentinelConfiguration = jedisConnectionFactory.getSentinelConfiguration();
            RedisSentinelConfiguration shadowSentinelConfiguration = springRedisConfigurationCopier.copyRedisSentinelConfiguration(sentinelConfiguration);
            shadowJedisConnectionFactory = new JedisConnectionFactory(shadowSentinelConfiguration, shadowClientConfiguration);
        }
        else {
            RedisStandaloneConfiguration standaloneConfiguration = jedisConnectionFactory.getStandaloneConfiguration();
            RedisStandaloneConfiguration shadowStandaloneConfiguration = springRedisConfigurationCopier.copyRedisStandaloneConfiguration(standaloneConfiguration);
            shadowJedisConnectionFactory = new JedisConnectionFactory(shadowStandaloneConfiguration, shadowClientConfiguration);
        }

        shadowJedisConnectionFactory.setConvertPipelineAndTxResults(redisConnectionFactory.getConvertPipelineAndTxResults());

        shadowJedisConnectionFactory.afterPropertiesSet();

        return shadowJedisConnectionFactory;
    }

    private static class ShadowJedisClientConfiguration implements JedisClientConfiguration {

        private final JedisClientConfiguration jedisClientConfiguration;

        public ShadowJedisClientConfiguration(JedisClientConfiguration jedisClientConfiguration) {
            this.jedisClientConfiguration = jedisClientConfiguration;
        }

        @Override
        public boolean isUseSsl() {
            return jedisClientConfiguration.isUseSsl();
        }

        @Override
        public Optional<SSLSocketFactory> getSslSocketFactory() {
            return jedisClientConfiguration.getSslSocketFactory();
        }

        @Override
        public Optional<SSLParameters> getSslParameters() {
            return jedisClientConfiguration.getSslParameters();
        }

        @Override
        public Optional<HostnameVerifier> getHostnameVerifier() {
            return jedisClientConfiguration.getHostnameVerifier();
        }

        @Override
        public boolean isUsePooling() {
            return jedisClientConfiguration.isUsePooling();
        }

        @Override
        public Optional<GenericObjectPoolConfig> getPoolConfig() {
            return jedisClientConfiguration.getPoolConfig();
        }

        @Override
        public Optional<String> getClientName() {
            return jedisClientConfiguration.getClientName().map(n -> (String) RedisShadowTable.shadow(n));
        }

        @Override
        public Duration getConnectTimeout() {
            return jedisClientConfiguration.getConnectTimeout();
        }

        @Override
        public Duration getReadTimeout() {
            return jedisClientConfiguration.getReadTimeout();
        }
    }

}
