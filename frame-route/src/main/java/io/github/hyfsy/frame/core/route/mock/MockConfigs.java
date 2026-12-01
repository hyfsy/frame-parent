package io.github.hyfsy.frame.core.route.mock;

import java.util.ArrayList;
import java.util.List;

public class MockConfigs {

    private boolean enabled;

    private List<MockConfig> mockConfigs;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<MockConfig> getMockConfigs() {
        if (this.mockConfigs == null) {
            this.mockConfigs = new ArrayList<>();
        }
        return mockConfigs;
    }

    public void setMockConfigs(List<MockConfig> mockConfigs) {
        this.mockConfigs = mockConfigs;
    }
}
