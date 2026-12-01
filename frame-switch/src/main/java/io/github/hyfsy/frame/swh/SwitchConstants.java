
package io.github.hyfsy.frame.swh;

import io.github.hyfsy.frame.common.constant.FrameConstants;

public class SwitchConstants {

    public static final String DEFAULT_API_PATH = "/v4/switch";
    public static final String SWITCH_ENDPOINT_API =
        "${" + FrameConstants.PROPERTY_PREFIX + ".switch.api-path:" + DEFAULT_API_PATH + "}";

}
