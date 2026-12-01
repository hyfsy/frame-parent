package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.connection.*;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;

import java.lang.reflect.Method;

public abstract class AbstractShadowRedisConnectionFactoryProxy<T extends RedisConnectionFactory> implements ShadowRedisConnectionFactoryProxy {

    protected final T redisConnectionFactory;
    protected final ShadowRedisConfigs shadowRedisConfigs;

    protected T shadowRedisConnectionFactory;

    public AbstractShadowRedisConnectionFactoryProxy(T redisConnectionFactory, ShadowRedisConfigs shadowRedisConfigs) {
        this.redisConnectionFactory = redisConnectionFactory;
        this.shadowRedisConfigs = shadowRedisConfigs;
    }

    public T getRedisConnectionFactory() {
        if (!shadowRedisConfigs.isEnabled() || !shadowRedisConfigs.isShadowRedisServer()) {
            return redisConnectionFactory;
        }

        if (shadowRedisConnectionFactory == null) {
            synchronized (this) {
                if (shadowRedisConnectionFactory == null) {
                    shadowRedisConnectionFactory = createShadowRedisConnectionFactory(redisConnectionFactory);
                }
            }
        }
        return shadowRedisConnectionFactory;
    }

    @Override
    public RedisConnection getConnection() {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return RedisShadowTable.createShadowConnectionProxy(getRedisConnectionFactory().getConnection());
        }
        return redisConnectionFactory.getConnection();
    }

    @Override
    public RedisClusterConnection getClusterConnection() {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return RedisShadowTable.createShadowConnectionProxy(getRedisConnectionFactory().getClusterConnection());
        }
        return redisConnectionFactory.getClusterConnection();
    }

    @Override
    public boolean getConvertPipelineAndTxResults() {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return getRedisConnectionFactory().getConvertPipelineAndTxResults();
        }
        return redisConnectionFactory.getConvertPipelineAndTxResults();
    }

    @Override
    public RedisSentinelConnection getSentinelConnection() {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return new ShadowConnectionRedisSentinelConnection(getRedisConnectionFactory().getSentinelConnection());
        }
        return redisConnectionFactory.getSentinelConnection();
    }

    @Override
    public DataAccessException translateExceptionIfPossible(RuntimeException ex) {
        if (shadowRedisConfigs.isEnabled() && shadowRedisConfigs.isShadowRedisServer()) {
            return getRedisConnectionFactory().translateExceptionIfPossible(ex);
        }
        return redisConnectionFactory.translateExceptionIfPossible(ex);
    }

    @Override
    public RedisConnectionFactory getShadowRedisConnectionFactory() {
        return shadowRedisConnectionFactory;
    }

    @Override
    public void close() throws Exception {
        if (shadowRedisConnectionFactory != null) {
            try {
                Method method = shadowRedisConnectionFactory.getClass().getMethod("destroy");
                method.invoke(shadowRedisConnectionFactory);
            } catch (Exception ignored) {
                // throw new RuntimeException(e);
            }
            shadowRedisConnectionFactory = null;
        }
    }

    protected abstract T createShadowRedisConnectionFactory(T redisConnectionFactory);

}
