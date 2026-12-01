package io.github.hyfsy.frame.core.route.shadow.baffle;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

import java.util.Collections;
import java.util.List;
import java.util.function.Function;

public class BaffleConfigsProxy extends BaffleConfigs {

    private final String                     appName;
    public final  GovernanceConfigRepository governanceConfigRepository;

    public BaffleConfigsProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
        this.appName = appName;
        this.governanceConfigRepository = governanceConfigRepository;
    }

    public boolean isEnabled() {
        return ifConfigPresent(BaffleConfigs::isEnabled, false);
    }

    public void setEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }

    public List<String> getWhiteList() {
        return ifConfigPresent(BaffleConfigs::getWhiteList, Collections.emptyList());
    }

    public void setWhiteList(List<String> whiteList) {
        throw new UnsupportedOperationException();
    }

    public List<BaffleConfig> getBaffleConfigs() {
        return ifConfigPresent(BaffleConfigs::getBaffleConfigs, Collections.emptyList());
    }

    public void setBaffleConfigs(List<BaffleConfig> baffleConfigs) {
        throw new UnsupportedOperationException();
    }

    protected <T> T ifConfigPresent(Function<BaffleConfigs, T> consumer, T defaultValue) {
        BaffleConfigs config =
                GovernanceConfigHelper.getBaffleConfigs(governanceConfigRepository.getGovernanceConfig(), appName);
        if (config != null) {
            T value = consumer.apply(config);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
