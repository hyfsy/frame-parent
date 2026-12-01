
package io.github.hyfsy.frame.core.route.shadow.cache.redis;

public class ShadowRedisConstants {

    public static final String TYPE_JEDIS = "jedis";
    public static final String TYPE_LETTUCE = "lettuce";
    public static final String TYPE_REDISSON = "redisson";

    public static final String MODE_SINGLE = "single";
    public static final String MODE_SENTINEL = "sentinel";
    public static final String MODE_CLUSTER = "cluster";

    public static boolean isJedis(String type) {
        return TYPE_JEDIS.equals(type);
    }

    public static boolean isLettuce(String type) {
        return TYPE_LETTUCE.equals(type);
    }

    public static boolean isRedisson(String type) {
        return TYPE_REDISSON.equals(type);
    }

    public static boolean isSingle(String mode) {
        return MODE_SINGLE.equals(mode);
    }

    public static boolean isSentinel(String mode) {
        return MODE_SENTINEL.equals(mode);
    }

    public static boolean isCluster(String mode) {
        return MODE_CLUSTER.equals(mode);
    }

}
