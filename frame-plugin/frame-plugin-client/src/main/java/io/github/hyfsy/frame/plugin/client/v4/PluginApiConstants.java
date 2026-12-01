
package io.github.hyfsy.frame.plugin.client.v4;

import io.github.hyfsy.frame.common.constant.FrameConstants;

public class PluginApiConstants {

    public static final String PROPERTY_API_PATH = FrameConstants.PROPERTY_PREFIX + "." + "plugin.api-path";
    @Deprecated
    public static final String LEGACY_DEFAULT_API_PATH = "/api/v4/plugin";
    public static final String DEFAULT_API_PATH = "/v4/plugin";
    public static final String API_PLUGIN_URL = "${" + PROPERTY_API_PATH + ":" + LEGACY_DEFAULT_API_PATH + "}";

}
