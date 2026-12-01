package io.github.hyfsy.frame.core.route.mock;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class MockConfigsProxy extends MockConfigs {

    private final String                     appName;
    public final  GovernanceConfigRepository governanceConfigRepository;

    public MockConfigsProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
        this.appName = appName;
        this.governanceConfigRepository = governanceConfigRepository;
    }

    @Override
    public boolean isEnabled() {
        return ifConfigPresent(c -> c.isEnabled(), true);
    }

    @Override
    public void setEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<MockConfig> getMockConfigs() {
        return ifConfigPresent(c -> c.getMockConfigs(), Collections.emptyList());
    }

    @Override
    public void setMockConfigs(List<MockConfig> mockConfigs) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<MockConfigs, T> consumer, T defaultValue) {
        MockConfigs config =
                GovernanceConfigHelper.getMockConfigs(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
