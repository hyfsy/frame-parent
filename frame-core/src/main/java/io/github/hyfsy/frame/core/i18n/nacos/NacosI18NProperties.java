
package io.github.hyfsy.frame.core.i18n.nacos;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".api.v4.i18n.nacos")
public class NacosI18NProperties {

    private String group = "DEFAULT_GROUP";
    private String fileExtension = "properties";
    private long timeout = 3000;
    private String basename = "messages";

    public String getGroup() {
        return group;
    }

    public void setGroup(String group) {
        this.group = group;
    }

    public String getFileExtension() {
        return fileExtension;
    }

    public void setFileExtension(String fileExtension) {
        this.fileExtension = fileExtension;
    }

    public long getTimeout() {
        return timeout;
    }

    public void setTimeout(long timeout) {
        this.timeout = timeout;
    }

    public String getBasename() {
        return basename;
    }

    public void setBasename(String basename) {
        this.basename = basename;
    }
}
