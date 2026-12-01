
package io.github.hyfsy.frame.swh;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".switch")
public class CompatibleSwitchProperties {

    private String dataId = "switch.yaml";
    private String globalConfigTag = "global";
    private String apiPath = SwitchConstants.DEFAULT_API_PATH;

    public String getDataId() {
        return dataId;
    }

    public void setDataId(String dataId) {
        this.dataId = dataId;
    }

    public String getGlobalConfigTag() {
        return globalConfigTag;
    }

    public void setGlobalConfigTag(String globalConfigTag) {
        this.globalConfigTag = globalConfigTag;
    }

    public String getApiPath() {
        return apiPath;
    }

    public void setApiPath(String apiPath) {
        this.apiPath = apiPath;
    }
}
