
package io.github.hyfsy.frame.core.route.switcher;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

import io.github.hyfsy.frame.common.constant.FrameConstants;

@RefreshScope
@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".switcher")
public class SwitcherConfigs {

    private List<SwitchConfig> configs;

    public List<SwitchConfig> getConfigs() {
        if (this.configs == null) {
            this.configs = new ArrayList<>();
        }
        return configs;
    }

    public void setConfigs(List<SwitchConfig> configs) {
        this.configs = configs;
    }

    public SwitchConfig getConfig(String key) {
        for (SwitchConfig config : configs) {
            if (config.getKey().equals(key)) {
                return config;
            }
        }
        return null;
    }

    public static class SwitchConfig {

        private String key;
        private boolean enabled;
        private List<String> users;
        private List<String> tags;
        /**
         * {@link GraceSwitcher.CustomSwitchProvider}
         */
        private String customClass;

        public String getKey() {
            return key;
        }

        public void setKey(String key) {
            this.key = key;
        }

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<String> getUsers() {
            if (this.users == null) {
                this.users = new ArrayList<>();
            }
            return users;
        }

        public void setUsers(List<String> users) {
            this.users = users;
        }

        public List<String> getTags() {
            if (this.tags == null) {
                this.tags = new ArrayList<>();
            }
            return tags;
        }

        public void setTags(List<String> tags) {
            this.tags = tags;
        }

        public String getCustomClass() {
            return customClass;
        }

        public void setCustomClass(String customClass) {
            this.customClass = customClass;
        }
    }
}
