package io.github.hyfsy.frame.core.route.shadow.baffle;

public class BaffleConfig {

    private boolean enabled;
    private String type;
    private String url;
    private String mockContent;
    private String mockType = "bsh";
    private String forwarding;
    private boolean blocked = false;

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

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getMockContent() {
        return mockContent;
    }

    public void setMockContent(String mockContent) {
        this.mockContent = mockContent;
    }

    public String getMockType() {
        return mockType;
    }

    public void setMockType(String mockType) {
        this.mockType = mockType;
    }

    public String getForwarding() {
        return forwarding;
    }

    public void setForwarding(String forwarding) {
        this.forwarding = forwarding;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

}
