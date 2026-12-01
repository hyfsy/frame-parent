package io.github.hyfsy.frame.core.route.shadow.mq;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

public class ShadowMQConfigsProxy extends ShadowMQConfigs {

    private final String                     appName;
    public final  GovernanceConfigRepository governanceConfigRepository;

    public ShadowMQConfigsProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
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

    public Set<String> getWhiteList() {
        return ifConfigPresent(c -> c.getWhiteList(), Collections.emptySet());
    }

    public void setWhiteList(Set<String> whiteList) {
        throw new UnsupportedOperationException();
    }

    public Map<String, String> getShadowMappings() {
        return ifConfigPresent(c -> c.getShadowMappings(), Collections.emptyMap());
    }

    public void setShadowMappings(Map<String, String> shadowMappings) {
        throw new UnsupportedOperationException();
    }

    public Map<String, ShadowMQConfig> getShadowMQConfigs() {
        return ifConfigPresent(c -> c.getShadowMQConfigs(), Collections.emptyMap());
    }

    public void setShadowMQConfigs(Map<String, ShadowMQConfig> shadowMQConfigs) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<ShadowMQConfigs, T> consumer, T defaultValue) {
        ShadowMQConfigs config =
                GovernanceConfigHelper.getShadowMQConfigs(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }

}
