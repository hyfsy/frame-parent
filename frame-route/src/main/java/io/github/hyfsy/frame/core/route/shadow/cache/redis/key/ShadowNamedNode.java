package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowRedisConfigs;
import org.springframework.data.redis.connection.NamedNode;

import java.util.List;
import java.util.Objects;

public class ShadowNamedNode implements NamedNode {

    private final NamedNode namedNode;

    public ShadowNamedNode(NamedNode namedNode) {
        this.namedNode = namedNode;
    }

    @Override
    public String getName() {
        String name = namedNode.getName();
        if (name == null) {
            return null;
        }
        boolean isHostAndPort = name.contains(":");
        if (isHostAndPort) {
            List<RedisNodeInfo> nodes = ShadowRedisConfigs.toNodes(name);
            if (!nodes.isEmpty()) {
                RedisNodeInfo redisNodeInfo = ShadowNode.shadow(nodes.get(0));
                if (redisNodeInfo != null) {
                    return redisNodeInfo.getKey() + ":" + redisNodeInfo.getPort();
                }
            }
        }
        return (String) RedisShadowTable.shadow(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        return namedNode.equals(o);
    }

    @Override
    public int hashCode() {
        return Objects.hash(namedNode);
    }
}
