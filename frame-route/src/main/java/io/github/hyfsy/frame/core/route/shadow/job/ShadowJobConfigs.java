package io.github.hyfsy.frame.core.route.shadow.job;

import java.util.ArrayList;
import java.util.List;

public class ShadowJobConfigs {

    private boolean enabled;

    private List<ShadowJobConfig> shadowJobConfigs;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<ShadowJobConfig> getShadowJobConfigs() {
        if (this.shadowJobConfigs == null) {
            this.shadowJobConfigs = new ArrayList<>();
        }
        return shadowJobConfigs;
    }

    public void setShadowJobConfigs(List<ShadowJobConfig> shadowJobConfigs) {
        this.shadowJobConfigs = shadowJobConfigs;
    }
}
