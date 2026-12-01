package io.github.hyfsy.frame.core.route.shadow;

import java.io.File;

public class ShadowConstants {

    public static final String PREFIX = "S_";

    public static final String DEFAULT_SHADOW_LOG_PATH = System.getProperty("user.home") + File.separator + "logs" + File.separator + "frame" + File.separator + "shadow";

    public static final boolean shadowSpringRabbitMQGroup = true;
    public static final boolean shadowRabbitMQRoutingKey = true;
    public static final boolean shadowSpringCacheSupportByteArrayAndCharArray = false;

    public static boolean isShadowPrefix(String name) {
        return name.startsWith(ShadowConstants.PREFIX);
    }

    public static String addShadowPrefix(String name) {
        return ShadowConstants.PREFIX + name;
    }

    public static String removeShadowPrefix(String name) {
        return name.substring(ShadowConstants.PREFIX.length());
    }
}
