package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfig;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;

import java.util.List;

public interface ShadowRedisConfigMatchStrategy {

    public ShadowRedisConfig match(ShadowRedisConfigs shadowRedisConfigs, List<RedisNodeInfo> redisNodeInfos);
}
