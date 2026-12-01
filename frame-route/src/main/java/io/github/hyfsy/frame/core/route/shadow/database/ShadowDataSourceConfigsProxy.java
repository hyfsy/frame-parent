package io.github.hyfsy.frame.core.route.shadow.database;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

import java.util.Collections;
import java.util.Map;
import java.util.function.Function;

public class ShadowDataSourceConfigsProxy extends ShadowDataSourceConfigs {

    private final String                     appName;
    public final  GovernanceConfigRepository governanceConfigRepository;

    public ShadowDataSourceConfigsProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
        this.appName = appName;
        this.governanceConfigRepository = governanceConfigRepository;
    }

    @Override
    public ShadowDataSourceConfig getShadowConfig(String url, String username) {
        return ifConfigPresent(c -> c.getShadowConfig(url, username), null);
    }

    @Override
    public ShadowDataSourceConfig getShadowConfig(String key) {
        return ifConfigPresent(c -> c.getShadowConfig(key), null);
    }

    public boolean isEnabled() {
        return ifConfigPresent(ShadowDataSourceConfigs::isEnabled, false);
    }

    public void setEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Map<String, ShadowDataSourceConfig> getShadowConfigMap() {
        return ifConfigPresent(ShadowDataSourceConfigs::getShadowConfigMap, Collections.emptyMap());
    }

    @Override
    public void setShadowConfigMap(Map<String, ShadowDataSourceConfig> shadowConfigMap) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<ShadowDataSourceConfigs, T> consumer, T defaultValue) {
        ShadowDataSourceConfigs config =
                GovernanceConfigHelper.getShadowDataSourceConfig(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
