package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.lettuce;

import io.github.hyfsy.frame.core.route.spring.ProxyUtils;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.AbstractShadowReactiveRedisConnectionFactoryProxy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.SpringRedisConfigurationCopier;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.ReadFrom;
import io.lettuce.core.resource.ClientResources;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.data.redis.connection.*;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;

import java.time.Duration;
import java.util.Optional;

public class LettuceShadowRedisConnectionFactoryProxy extends AbstractShadowReactiveRedisConnectionFactoryProxy<LettuceConnectionFactory> {

    private final SpringRedisConfigurationCopier springRedisConfigurationCopier;

    public LettuceShadowRedisConnectionFactoryProxy(LettuceConnectionFactory redisConnectionFactory, ShadowRedisConfigs shadowRedisConfigs) {
        super(redisConnectionFactory, shadowRedisConfigs);
        this.springRedisConfigurationCopier = new SpringRedisConfigurationCopier(shadowRedisConfigs);
    }

    @Override
    protected LettuceConnectionFactory createShadowRedisConnectionFactory(LettuceConnectionFactory lettuceConnectionFactory) {
        LettuceConnectionFactory shadowLettuceConnectionFactory = new LettuceConnectionFactory();

        lettuceConnectionFactory = ProxyUtils.getOriginTarget(lettuceConnectionFactory);
        boolean isCluster = lettuceConnectionFactory.isClusterAware();
        boolean isSentinel = lettuceConnectionFactory.isRedisSentinelAware();
        boolean isSocket = lettuceConnectionFactory.getSocketConfiguration() != null;
        RedisConfiguration redisConfiguration = Reflect.on(lettuceConnectionFactory).get("configuration");
        boolean isStaticMasterReplica = RedisConfiguration.isStaticMasterReplicaConfiguration(redisConfiguration);

        ShadowLettuceClientConfiguration shadowLettuceClientConfiguration;
        LettuceClientConfiguration clientConfiguration = lettuceConnectionFactory.getClientConfiguration();
        if (clientConfiguration instanceof LettucePoolingClientConfiguration) {
            shadowLettuceClientConfiguration = new ShadowLettucePoolingClientConfiguration((LettucePoolingClientConfiguration) clientConfiguration);
        }
        else {
            shadowLettuceClientConfiguration = new ShadowLettuceClientConfiguration(clientConfiguration);
        }

        if (isCluster) {
            RedisClusterConfiguration clusterConfiguration = lettuceConnectionFactory.getClusterConfiguration();
            RedisClusterConfiguration shadowClusterConfiguration = springRedisConfigurationCopier.copyRedisClusterConfiguration(clusterConfiguration);
            shadowLettuceConnectionFactory = new LettuceConnectionFactory(shadowClusterConfiguration, shadowLettuceClientConfiguration);
        }
        else if (isSentinel) {
            RedisSentinelConfiguration sentinelConfiguration = lettuceConnectionFactory.getSentinelConfiguration();
            RedisSentinelConfiguration shadowSentinelConfiguration = springRedisConfigurationCopier.copyRedisSentinelConfiguration(sentinelConfiguration);
            shadowLettuceConnectionFactory = new LettuceConnectionFactory(shadowSentinelConfiguration, shadowLettuceClientConfiguration);
        }
        else if (isSocket) {
            RedisSocketConfiguration socketConfiguration = lettuceConnectionFactory.getSocketConfiguration();
            RedisSocketConfiguration shadowSocketConfiguration = springRedisConfigurationCopier.copyRedisSocketConfiguration(socketConfiguration);
            shadowLettuceConnectionFactory = new LettuceConnectionFactory(shadowSocketConfiguration, shadowLettuceClientConfiguration);
        }
        else if (isStaticMasterReplica) {
            RedisStaticMasterReplicaConfiguration staticMasterReplicaConfiguration = (RedisStaticMasterReplicaConfiguration) redisConfiguration;
            RedisStaticMasterReplicaConfiguration shadowStaticMasterReplicaConfiguration = springRedisConfigurationCopier.copyRedisStaticMasterReplicaConfiguration(staticMasterReplicaConfiguration);
            shadowLettuceConnectionFactory = new LettuceConnectionFactory(shadowStaticMasterReplicaConfiguration, shadowLettuceClientConfiguration);
        }
        else {
            RedisStandaloneConfiguration standaloneConfiguration = lettuceConnectionFactory.getStandaloneConfiguration();
            RedisStandaloneConfiguration shadowStandaloneConfiguration = springRedisConfigurationCopier.copyRedisStandaloneConfiguration(standaloneConfiguration);
            shadowLettuceConnectionFactory = new LettuceConnectionFactory(shadowStandaloneConfiguration, shadowLettuceClientConfiguration);
        }

        shadowLettuceConnectionFactory.setValidateConnection(redisConnectionFactory.getValidateConnection());
        shadowLettuceConnectionFactory.setShareNativeConnection(redisConnectionFactory.getShareNativeConnection());
        shadowLettuceConnectionFactory.setConvertPipelineAndTxResults(redisConnectionFactory.getConvertPipelineAndTxResults());

        shadowLettuceConnectionFactory.afterPropertiesSet();

        return shadowLettuceConnectionFactory;
    }

    private static class ShadowLettuceClientConfiguration implements LettuceClientConfiguration {

        private final LettuceClientConfiguration lettuceClientConfiguration;

        public ShadowLettuceClientConfiguration(LettuceClientConfiguration lettuceClientConfiguration) {
            this.lettuceClientConfiguration = lettuceClientConfiguration;
        }

        @Override
        public boolean isUseSsl() {
            return lettuceClientConfiguration.isUseSsl();
        }

        @Override
        public boolean isVerifyPeer() {
            return lettuceClientConfiguration.isVerifyPeer();
        }

        @Override
        public boolean isStartTls() {
            return lettuceClientConfiguration.isStartTls();
        }

        @Override
        public Optional<ClientResources> getClientResources() {
            return lettuceClientConfiguration.getClientResources();
        }

        @Override
        public Optional<ClientOptions> getClientOptions() {
            return lettuceClientConfiguration.getClientOptions();
        }

        @Override
        public Optional<String> getClientName() {
            return lettuceClientConfiguration.getClientName().map(s -> (String) RedisShadowTable.shadow(s));
        }

        @Override
        public Optional<ReadFrom> getReadFrom() {
            return lettuceClientConfiguration.getReadFrom();
        }

        @Override
        public Duration getCommandTimeout() {
            return lettuceClientConfiguration.getCommandTimeout();
        }

        @Override
        public Duration getShutdownTimeout() {
            return lettuceClientConfiguration.getShutdownTimeout();
        }
    }

    private static class ShadowLettucePoolingClientConfiguration extends ShadowLettuceClientConfiguration implements LettucePoolingClientConfiguration {

        private final LettucePoolingClientConfiguration lettucePoolingClientConfiguration;

        public ShadowLettucePoolingClientConfiguration(LettucePoolingClientConfiguration lettucePoolingClientConfiguration) {
            super(lettucePoolingClientConfiguration);
            this.lettucePoolingClientConfiguration = lettucePoolingClientConfiguration;
        }

        @Override
        public GenericObjectPoolConfig getPoolConfig() {
            return lettucePoolingClientConfiguration.getPoolConfig();
        }
    }

}
