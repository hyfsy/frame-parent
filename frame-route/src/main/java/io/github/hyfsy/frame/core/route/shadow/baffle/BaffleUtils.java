package io.github.hyfsy.frame.core.route.shadow.baffle;

import com.alibaba.fastjson.JSON;

import java.lang.reflect.Type;

public class BaffleUtils {

    public static BaffleConfig getConfigByRPC(BaffleConfigs baffleConfigs, String className, String methodName) {
        for (BaffleConfig baffleConfig : baffleConfigs.getBaffleConfigs()) {

            if (!baffleConfig.isEnabled()) {
                continue;
            }

            String key = baffleConfig.getUrl();

            if (key == null || key.trim().isEmpty()) {
                continue;
            }

            if (matchRPC(key, className, methodName)) {
                return baffleConfig;
            }
        }
        return failed();
    }

    public static BaffleConfig getConfigByURL(BaffleConfigs baffleConfigs, String url) {
        for (BaffleConfig baffleConfig : baffleConfigs.getBaffleConfigs()) {
            String key = baffleConfig.getUrl();
            if (matchURL(key, url)) {
                return baffleConfig;
            }
        }
        return failed();

    }

    public static BaffleConfig success() {
        BaffleConfig baffleConfig = new BaffleConfig();
        baffleConfig.setEnabled(true);
        baffleConfig.setType("white");
        baffleConfig.setBlocked(false);
        return baffleConfig;
    }

    public static BaffleConfig failed() {
        BaffleConfig baffleConfig = new BaffleConfig();
        baffleConfig.setEnabled(true);
        baffleConfig.setType("white");
        baffleConfig.setBlocked(true);
        return baffleConfig;
    }

    private static boolean matchRPC(String key, String className, String methodName) {
        String matchKey = className;
        if (methodName != null && !methodName.trim().isEmpty()) {
            matchKey += "#" + methodName;
        }
        if (key.equals(matchKey)) {
            return true;
        }
        // className#methodName
        if (key.contains("#")) {
            key = key.substring(key.indexOf("#"));
        }
        return key.equals(matchKey);
    }

    private static boolean matchURL(String key, String matchKey) {

        int i = matchKey.indexOf("?");
        if (i != -1) {
            matchKey = matchKey.substring(0, i);
        }
        i = matchKey.indexOf("#");
        if (i != -1) {
            matchKey = matchKey.substring(0, i);
        }

        if (key.endsWith("/")) {
            key = key.substring(0, key.length() - 1);
        }
        if (matchKey.endsWith("/")) {
            matchKey = matchKey.substring(0, matchKey.length() - 1);
        }

        if (matchKey.equals(key)) {
            return true;
        }

        // 仅保留path部分
        i = matchKey.indexOf("://");
        if (i != -1) {
            // url = url.substring(i + 3);
            int urlIdx = matchKey.indexOf("/", i + 3 + 1);
            if (urlIdx != -1) {
                matchKey = matchKey.substring(urlIdx + 1);
            }
        } else {
            int urlIdx = matchKey.indexOf("/");
            if (urlIdx != -1) {
                matchKey = matchKey.substring(urlIdx + 1);
            }
        }
        i = key.indexOf("://");
        if (i != -1) {
            // key = key.substring(i + 3);
            int urlIdx = key.indexOf("/", i + 3 + 1);
            if (urlIdx != -1) {
                key = key.substring(urlIdx + 1);
            }
        } else {
            int urlIdx = key.indexOf("/");
            if (urlIdx != -1) {
                key = key.substring(urlIdx + 1);
            }
        }

        if (matchKey.equals(key)) {
            return true;
        }

        String[] keySplit = key.split("/");
        String[] matchKeySplit = matchKey.split("/");

        if (keySplit.length != matchKeySplit.length) {
            return false;
        }

        for (int j = 0; j < keySplit.length; j++) {
            String ks = keySplit[j];
            String mks = matchKeySplit[j];
            if (ks.equals(mks)) {
                continue;
            }
            // 占位符模式忽略
            if (mks.startsWith("{") && mks.endsWith("}")) {
                continue;
            }
            return false;
        }

        return true;
    }

    public static <T> T parseValue(Object value, Type type) {
        if (type instanceof Class) {
            if (((Class<?>) type).isInstance(value)) {
                return (T) value;
            }
        }
        String json;
        if (value instanceof String) {
            json = (String) value;
        }
        else {
            json = JSON.toJSONString(value);
        }
        return JSON.parseObject(json, type);
    }
}
