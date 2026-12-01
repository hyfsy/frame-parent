package io.github.hyfsy.frame.core.route.shadow.job;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

public class ShadowJobConfigsProxy extends ShadowJobConfigs {

    private final String                     appName;
    public final  GovernanceConfigRepository governanceConfigRepository;

    public ShadowJobConfigsProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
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
    public List<ShadowJobConfig> getShadowJobConfigs() {
        return ifConfigPresent(c -> c.getShadowJobConfigs(), Collections.emptyList());
    }

    @Override
    public void setShadowJobConfigs(List<ShadowJobConfig> shadowJobConfigs) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<ShadowJobConfigs, T> consumer, T defaultValue) {
        ShadowJobConfigs config =
                GovernanceConfigHelper.getShadowJobConfigs(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
