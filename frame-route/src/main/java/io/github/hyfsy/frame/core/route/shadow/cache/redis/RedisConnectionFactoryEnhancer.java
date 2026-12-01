package io.github.hyfsy.frame.core.route.shadow.cache.redis;

import io.github.hyfsy.frame.common.enhance.*;
import org.springframework.data.redis.connection.*;

public class RedisConnectionFactoryEnhancer {

    public static Enhance getEnhance(RedisConnectionFactoryEnhanceBehavior redisConnectionFactoryEnhanceBehavior) {

        return new Enhance()
                // 连接切换、key映射，兼容三种redis客户端
                .addEnhanceClass(new EnhanceClass(RedisConnectionFactory.class) // 同时包含了reactive
                        .addEnhanceMethod("getConnection", redisConnectionFactoryEnhanceBehavior)
                        .addEnhanceMethod("getClusterConnection", redisConnectionFactoryEnhanceBehavior)
                        .addEnhanceMethod("getSentinelConnection", redisConnectionFactoryEnhanceBehavior)
                )
                ;
    }

}
