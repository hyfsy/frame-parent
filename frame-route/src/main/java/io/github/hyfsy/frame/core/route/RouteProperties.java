
package io.github.hyfsy.frame.core.route;

import org.springframework.boot.context.properties.ConfigurationProperties;

import io.github.hyfsy.frame.common.constant.FrameConstants;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".route")
public class RouteProperties {

    /**
     * 启用路由功能
     */
    private boolean enabled = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
