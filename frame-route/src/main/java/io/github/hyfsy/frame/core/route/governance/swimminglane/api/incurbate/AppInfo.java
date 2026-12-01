
package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import io.github.hyfsy.frame.common.constant.FrameConstants;

import java.util.UUID;

public class AppInfo {

    public static final String KEY_REGION_ID = "REGION_ID";
    public static final String KEY_NAMESPACE_ID = "NAMESPACE_ID";
    public static final String KEY_APP_ID = "APP_ID";
    public static final String KEY_SOURCE = "SOURCE";
    public static final String KEY_LANE_DEGRADE_TO_BASE = FrameConstants.PROPERTY_PREFIX + ".route.lane.degrade-to-base";

    public static final String DEFAULT_REGION_ID = "default"; // cn-shanghai
    public static final String DEFAULT_NAMESPACE_ID = "DEFAULT";
    public static final String DEFAULT_SOURCE = "NACOS";
    public static final boolean DEFAULT_LANE_DEGRADE_TO_BASE = true;

    private static String regionId;
    private static String namespaceId;
    private static String appId;
    private static String source;
    // 只支持应用实例粒度配置
    private static boolean degradeToBaseline;

    public static String getRegionId() {
        return regionId;
    }

    public static String getNamespaceId() {
        return namespaceId;
    }

    public static String getAppId() {
        return appId;
    }

    public static String getSource() {
        return source;
    }

    public static boolean isDegradeToBaseline() {
        return degradeToBaseline;
    }

    static {
        init();
    }

    private static void init() {
        regionId = System.getProperty(KEY_REGION_ID, System.getenv(KEY_REGION_ID) != null ? System.getenv(KEY_REGION_ID) : DEFAULT_REGION_ID);
        namespaceId = System.getProperty(KEY_NAMESPACE_ID, System.getenv(KEY_NAMESPACE_ID) != null ? System.getenv(KEY_NAMESPACE_ID) : DEFAULT_NAMESPACE_ID);
        appId = System.getProperty(KEY_APP_ID, System.getenv(KEY_APP_ID) != null ? System.getenv(KEY_APP_ID) : UUID.randomUUID().toString().replace("-", ""));
        source = System.getProperty(KEY_SOURCE, System.getenv(KEY_SOURCE) != null ? System.getenv(KEY_SOURCE) : DEFAULT_SOURCE);
        degradeToBaseline = Boolean.parseBoolean(System.getProperty(KEY_LANE_DEGRADE_TO_BASE, System.getenv(KEY_LANE_DEGRADE_TO_BASE) != null ? System.getenv(KEY_LANE_DEGRADE_TO_BASE) : String.valueOf(DEFAULT_LANE_DEGRADE_TO_BASE)));
    }
}
