
package io.github.hyfsy.frame.core.route.governance.zone;

public class AvailabilityZoneConfig {

    private boolean enabled = true;

    /**
     * 当前应用在某个可用区部署的实例占比超过此阈值时，才会开启该可用区的同AZ路由功能
     */
    private double ratio = 20;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public double getRatio() {
        return ratio;
    }

    public void setRatio(double ratio) {
        this.ratio = ratio;
    }
}
