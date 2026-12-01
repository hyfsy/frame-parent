package io.github.hyfsy.frame.core.route.shadow.baffle;

import java.util.List;

public class BaffleConfigs {

    private boolean enabled;
    private List<String> whiteList;
    private List<BaffleConfig> baffleConfigs;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getWhiteList() {
        return whiteList;
    }

    public void setWhiteList(List<String> whiteList) {
        this.whiteList = whiteList;
    }

    public List<BaffleConfig> getBaffleConfigs() {
        return baffleConfigs;
    }

    public void setBaffleConfigs(List<BaffleConfig> baffleConfigs) {
        this.baffleConfigs = baffleConfigs;
    }
}
