package io.github.hyfsy.frame.core.route.shadow.cache.redis;

public class ShadowInfoSupplier {

    private static volatile LongTTLSupplier ttlSupplier = () -> -1;
    private static volatile NodeMapper nodeMapper = null;

    public static void setTTLSupplier(LongTTLSupplier ttlSupplier) {
        ShadowInfoSupplier.ttlSupplier = ttlSupplier;
    }

    public static void setNodeMapper(NodeMapper nodeMapper) {
        ShadowInfoSupplier.nodeMapper = nodeMapper;
    }

    public static NodeMapper getNodeMapper() {
        return nodeMapper;
    }

    public static long getShadowMillisTTL() {
        return ttlSupplier.get();
    }

    @FunctionalInterface
    public static interface LongTTLSupplier {
        long get();
    }

    public static interface NodeMapper {
        RedisNodeInfo map(RedisNodeInfo node);
        RedisNodeInfo unmap(RedisNodeInfo node);
    }
}
