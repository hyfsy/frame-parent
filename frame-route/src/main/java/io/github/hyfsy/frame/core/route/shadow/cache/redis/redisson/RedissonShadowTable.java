package io.github.hyfsy.frame.core.route.shadow.cache.redis.redisson;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.ShadowKey;
import org.redisson.api.LocalCachedMapOptions;
import org.redisson.api.RObject;

import java.util.*;

public class RedissonShadowTable {

    public static Object shadow(Object key) {
        if (key == null) {
            return null;
        }
        if (key instanceof String) {
            return ShadowKey.shadow((String) key);
        }
        else if (key instanceof String[]) {
            String[] keyArray = (String[]) key;
            String[] shadowKeyArray = new String[keyArray.length];
            for (int i = 0; i < keyArray.length; i++) {
                shadowKeyArray[i] = (String) shadow(keyArray[i]);
            }
            return shadowKeyArray;
        }
        else if (key instanceof Collection) {
            List<Object> arg = (List<Object>) key;
            List<Object> list = new ArrayList<>();
            for (Object o : arg) {
                list.add(shadow(o));
            }
            return list;
        }
        else if (key instanceof Map) {
            Map<String, Object> arg = (Map<String, Object>) key;
            Map<String, Object> map = new LinkedHashMap<>(arg);
            for (Map.Entry<String, ?> entry : arg.entrySet()) {
                map.put((String) shadow(entry.getKey()), entry.getValue());
            }
            return map;
        }
        else if (key instanceof RObject[]) {
            RObject[] objects = (RObject[]) key;
            RObject[] shadowObjects = new RObject[objects.length];
            for (int i = 0; i < objects.length; i++) {
                shadowObjects[i] = RedissonClientEnhancer.createShadowObjectProxy(objects[i]);
            }
            return shadowObjects;
        }
        else {
            log(key);
            return key;
        }
    }

    public static Object shadowTTL(Object key, long millis) {
        if (key == null) {
            return null;
        }
        // 不处理
        else if (millis == -1) {
            return key;
        }
        else if (key instanceof Long) {
            return Math.min((Long) key, millis);
        }
        else if (key instanceof LocalCachedMapOptions) {
            LocalCachedMapOptions<?, ?> options = (LocalCachedMapOptions<?, ?>) key;
            long ttl = Math.min(options.getTimeToLiveInMillis(), millis);
            long idle = Math.min(options.getMaxIdleInMillis(), millis);
            options.timeToLive(ttl).maxIdle(idle);
            return options;
        }
        else if (key instanceof Date) {
            long ttl = Math.min(((Date) key).getTime(), millis);
            return new Date(ttl);
        }
        else {
            log(key);
            return key;
        }
    }

    private static void log(Object key) {
        Loggers.SHADOW.warn("Unsupported to shadow redis key: {}", key);
    }
}
