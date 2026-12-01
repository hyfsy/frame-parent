package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.strategy;

import java.util.*;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConfigMatchStrategy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfig;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;

public class NodeMatchStrategy implements ShadowRedisConfigMatchStrategy {

    private final Integer database;

    public NodeMatchStrategy(Integer database) {
        this.database = database;
    }

    @Override
    public ShadowRedisConfig match(ShadowRedisConfigs shadowRedisConfigs, List<RedisNodeInfo> redisNodeInfos) {

        if (redisNodeInfos.isEmpty()) {
            return null;
        }

        RedisNodeInfo redisNodeInfo = redisNodeInfos.get(0);

        String host = redisNodeInfo.getHost();
        Integer port = redisNodeInfo.getPort();

        String key = ShadowRedisConfigs.getKey(host, port, database);
        ShadowRedisConfig shadowRedisConfig = shadowRedisConfigs.getShadowRedisConfig(key);
        if (shadowRedisConfig == null) {
            key = ShadowRedisConfigs.getKey(host, port);
            shadowRedisConfig = shadowRedisConfigs.getShadowRedisConfig(key);
        }
        if (shadowRedisConfig != null && shadowRedisConfig.isEnabled()) { //  && shadowRedisConfig.getType().equals(ShadowRedisConstants.TYPE_JEDIS)
            return shadowRedisConfig;
        }

        return null;
    }
}
