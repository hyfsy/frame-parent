
package io.github.hyfsy.frame.core.route.shadow;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".shadow")
public class ShadowProperties {

    /**
     * 启用功能
     */
    private boolean enabled = false;

    /**
     * 影子日志
     */
    private final Log log = new Log();

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Log getLog() {
        return log;
    }

    public static class Log {

        /**
         * 启用功能
         */
        private boolean enabled = false;

        /**
         * 影子日志保存路径
         */
        private String path = ShadowConstants.DEFAULT_SHADOW_LOG_PATH;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }
}
