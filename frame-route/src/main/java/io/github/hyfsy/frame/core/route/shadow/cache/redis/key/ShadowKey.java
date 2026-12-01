package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;

public class ShadowKey {

    public static String shadow(String key) {
        if (key == null || key.trim().isEmpty()) {
            return key;
        }
        if (ShadowConstants.isShadowPrefix(key)) {
            return key;
        }
        return ShadowConstants.addShadowPrefix(key);
    }

    public static byte[] shadow(byte[] key) {
        if (key == null || key.length == 0) {
            return key;
        }
        return shadow(new String(key)).getBytes();
    }

    public static byte[][] shadow(byte[][] keys) {
        if (keys == null || keys.length == 0) {
            return keys;
        }
        byte[][] shadowKeys = new byte[keys.length][];
        for (int i = 0; i < keys.length; i++) {
            byte[] key = keys[i];
            shadowKeys[i] = shadow(key);
        }
        return shadowKeys;
    }
}
