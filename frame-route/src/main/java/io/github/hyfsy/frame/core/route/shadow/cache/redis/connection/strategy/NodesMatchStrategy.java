package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.strategy;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.connection.ShadowRedisConfigMatchStrategy;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfig;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;

import java.util.*;

public class NodesMatchStrategy implements ShadowRedisConfigMatchStrategy {

    @Override
    public ShadowRedisConfig match(ShadowRedisConfigs shadowRedisConfigs, List<RedisNodeInfo> redisNodeInfos) {

        Map<String, ShadowRedisConfig> shadowRedisConfigsMap = shadowRedisConfigs.getShadowRedisConfigs();
        if (shadowRedisConfigsMap != null) {
            Set<String> keys = shadowRedisConfigsMap.keySet();
            ShadowRedisConfig shadowRedisConfig = null;
            for (String key : keys) {
                List<String> nodes = Arrays.asList(key.split(","));
                Set<String> clusterNodes = new HashSet<>();

                for (RedisNodeInfo clusterNode : redisNodeInfos) {
                    String clusterKey = ShadowRedisConfigs.getKey(clusterNode.getHost(), clusterNode.getPort());
                    clusterNodes.add(clusterKey);
                }
                if (nodes.size() == clusterNodes.size() && clusterNodes.containsAll(nodes)) {
                    shadowRedisConfig = shadowRedisConfigs.getShadowRedisConfig(key);
                    break;
                }
            }
            if (shadowRedisConfig != null && shadowRedisConfig.isEnabled()) {
                // List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(shadowRedisConfig);
                //
                // if (!nodes.isEmpty()) {
                //     Set<RedisNode> shadowClusters = new LinkedHashSet<>();
                //
                //     for (RedisNodeInfo node : nodes) {
                //         RedisNode.RedisNodeBuilder builder = RedisNode.newRedisNode();
                //         // builder.withId();
                //         // builder.withName();
                //         builder.listeningAt(node.getHost(), node.getPort());
                //         // builder.promotedAs();
                //         // if (node.getMaster() != null) {
                //         //     builder.slaveOf(node.getMaster());
                //         // }
                //         RedisNode redisNode = builder.build();
                //         shadowClusters.add(redisNode);
                //     }
                //
                //     clusters = shadowClusters;
                // }

                return shadowRedisConfig;

            }

        }

        return null;
    }
}
