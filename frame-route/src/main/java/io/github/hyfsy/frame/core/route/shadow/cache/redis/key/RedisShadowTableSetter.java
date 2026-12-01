package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowInfoSupplier;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfig;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.List;

public class RedisShadowTableSetter implements ApplicationContextAware {

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ShadowRedisConfigs shadowRedisConfigs = applicationContext.getBean(ShadowRedisConfigs.class);
        ShadowInfoSupplier.setTTLSupplier(() -> {
            double maxExpireTime = shadowRedisConfigs.getMaxExpireTime();
            if (maxExpireTime == -1) {
                return -1;
            }
            // to millis
            return (long) (maxExpireTime * 60 * 60 * 1000L);
        });
        ShadowInfoSupplier.setNodeMapper(new ShadowInfoSupplier.NodeMapper() {
            @Override
            public RedisNodeInfo map(RedisNodeInfo node) {
                String key = ShadowRedisConfigs.getKey(node.getHost(), node.getPort(), node.getDatabase());
                ShadowRedisConfig shadowRedisConfig = shadowRedisConfigs.getShadowRedisConfig(key);
                if (shadowRedisConfig == null) {
                    return null;
                }
                List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(shadowRedisConfig);
                if (nodes.isEmpty()) {
                    return null;
                }
                return nodes.get(0);
            }

            @Override
            public RedisNodeInfo unmap(RedisNodeInfo node) {
                RedisNodeInfo unmapNode = null;
                for (String key : shadowRedisConfigs.getShadowRedisConfigs().keySet()) {
                    if (key.contains(",")) {
                        continue;
                    }
                    List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(shadowRedisConfigs.getShadowRedisConfig(key));
                    if (nodes.size() != 1) {
                        continue;
                    }
                    RedisNodeInfo redisNodeInfo = nodes.get(0);
                    if (redisNodeInfo.getHost().equals(node.getHost())
                            && redisNodeInfo.getPort().equals(node.getPort())
                            && redisNodeInfo.getDatabase().equals(node.getDatabase())) {
                        unmapNode = redisNodeInfo;
                        break;
                    }
                }
                return unmapNode;
            }
        });
    }
}
