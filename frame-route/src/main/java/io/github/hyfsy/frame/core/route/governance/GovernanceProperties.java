
package io.github.hyfsy.frame.core.route.governance;

import org.springframework.boot.context.properties.ConfigurationProperties;

import io.github.hyfsy.frame.common.constant.FrameConstants;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".governance")
public class GovernanceProperties {

    public static final String DEFAULT_CONFIG_ID = "governance.json";

    private boolean enabled = true;
    private final Config config = new Config();
    private final Lossless lossless = new Lossless();

    public static class Config {
        private String id = DEFAULT_CONFIG_ID;

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }
    }

    public static class Lossless {

        private boolean enabled = true;

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Config getConfig() {
        return config;
    }

    public Lossless getLossless() {
        return lossless;
    }
}
