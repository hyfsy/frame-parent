package io.github.hyfsy.frame.core.route.shadow.cache.redis;

import java.util.*;
import java.util.function.Function;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

public class ShadowRedisConfigsProxy extends ShadowRedisConfigs {

    private final String                     appName;
    public final  GovernanceConfigRepository governanceConfigRepository;

    public ShadowRedisConfigsProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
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
    public boolean isShadowRedisServer() {
        return ifConfigPresent(c -> c.isShadowRedisServer(), false);
    }

    @Override
    public void setShadowRedisServer(boolean shadowRedisServer) {
        throw new UnsupportedOperationException();
    }

    @Override
    public double getMaxExpireTime() {
        return ifConfigPresent(c -> c.getMaxExpireTime(), -1D);
    }

    @Override
    public void setMaxExpireTime(double maxExpireTime) {
        throw new UnsupportedOperationException();
    }

    public Set<String> getWhiteList() {
        return ifConfigPresent(c -> c.getWhiteList(), Collections.emptySet());
    }

    public void setWhiteList(Set<String> whiteList) {
        throw new UnsupportedOperationException();
    }

    @Override
    public ShadowRedisConfig getShadowRedisConfig(String key) {
        return ifConfigPresent(c -> c.getShadowRedisConfig(key), null);
    }

    @Override
    public Map<String, ShadowRedisConfig> getShadowRedisConfigs() {
        return ifConfigPresent(c -> c.getShadowRedisConfigs(), Collections.emptyMap());
    }

    @Override
    public void setShadowRedisConfigs(Map<String, ShadowRedisConfig> shadowRedisConfigs) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<ShadowRedisConfigs, T> consumer, T defaultValue) {
        ShadowRedisConfigs config =
                GovernanceConfigHelper.getShadowRedisConfigs(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
