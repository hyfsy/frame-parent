package io.github.hyfsy.frame.core.route.shadow.mq;

import java.util.Map;
import java.util.Set;

public class ShadowMQConfigs {

    private boolean enabled = true;

    // TODO
    private Set<String> whiteList;

    private Map<String, String> shadowMappings;

    private Map<String, ShadowMQConfig> shadowMQConfigs;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Set<String> getWhiteList() {
        return whiteList;
    }

    public void setWhiteList(Set<String> whiteList) {
        this.whiteList = whiteList;
    }

    public Map<String, String> getShadowMappings() {
        return shadowMappings;
    }

    public void setShadowMappings(Map<String, String> shadowMappings) {
        this.shadowMappings = shadowMappings;
    }

    public Map<String, ShadowMQConfig> getShadowMQConfigs() {
        return shadowMQConfigs;
    }

    public void setShadowMQConfigs(Map<String, ShadowMQConfig> shadowMQConfigs) {
        this.shadowMQConfigs = shadowMQConfigs;
    }
}
