package io.github.hyfsy.frame.core.route.shadow.mq;

public class ShadowMQConfig {

    private boolean enabled = true;
    private String node;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getNode() {
        return node;
    }

    public void setNode(String node) {
        this.node = node;
    }
}
