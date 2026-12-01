package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.RedisNodeInfo;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowInfoSupplier;

public class ShadowNode {

    // 参数
    public static RedisNodeInfo shadow(RedisNodeInfo node) {
        // 参数情况
        RedisNodeInfo tempNode = shadowNode0(node);
        // 返回值情况
        if (tempNode == null || tempNode == node) {
            tempNode = reverseShadowNode0(node);
        }
        // 无配置情况
        if (tempNode == null || tempNode == node) {
            tempNode = node;
        }
        return tempNode;
    }

    // 参数
    private static RedisNodeInfo shadowNode0(RedisNodeInfo node) {
        ShadowInfoSupplier.NodeMapper nodeMapper = ShadowInfoSupplier.getNodeMapper();
        if (nodeMapper == null) {
            return null;
        }
        return nodeMapper.map(node);
    }

    // 返回值
    private static RedisNodeInfo reverseShadowNode0(RedisNodeInfo node) {
        ShadowInfoSupplier.NodeMapper nodeMapper = ShadowInfoSupplier.getNodeMapper();
        if (nodeMapper == null) {
            return null;
        }
        return nodeMapper.unmap(node);
    }
}
