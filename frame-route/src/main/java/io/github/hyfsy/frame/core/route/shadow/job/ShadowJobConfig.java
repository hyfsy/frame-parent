package io.github.hyfsy.frame.core.route.shadow.job;

public class ShadowJobConfig {

    private boolean enabled = true;
    private String type;
    private String name;

    private String dataType;
    private String cron;
    private Long fixRate;
    private Long fixDelay;
    private Long initialDelay;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDataType() {
        return dataType;
    }

    public void setDataType(String dataType) {
        this.dataType = dataType;
    }

    public String getCron() {
        return cron;
    }

    public void setCron(String cron) {
        this.cron = cron;
    }

    public Long getFixRate() {
        return fixRate;
    }

    public void setFixRate(Long fixRate) {
        this.fixRate = fixRate;
    }

    public Long getFixDelay() {
        return fixDelay;
    }

    public void setFixDelay(Long fixDelay) {
        this.fixDelay = fixDelay;
    }

    public Long getInitialDelay() {
        return initialDelay;
    }

    public void setInitialDelay(Long initialDelay) {
        this.initialDelay = initialDelay;
    }
}
