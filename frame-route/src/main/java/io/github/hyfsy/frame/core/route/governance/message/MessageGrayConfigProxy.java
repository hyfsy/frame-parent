
package io.github.hyfsy.frame.core.route.governance.message;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 方便当前服务内直接使用
 */
public class MessageGrayConfigProxy extends MessageGrayConfig {

    private final String appName;
    public final GovernanceConfigRepository governanceConfigRepository;

    public MessageGrayConfigProxy(String appName, GovernanceConfigRepository governanceConfigRepository) {
        this.appName = appName;
        this.governanceConfigRepository = governanceConfigRepository;
    }

    public boolean isEnabled() {
        return ifMessageGrayConfigPresent(MessageGrayConfig::isEnabled, true);
    }

    public void setEnabled(boolean enabled) {
        throw new UnsupportedOperationException();
    }

    public List<String> getIgnoredTags() {
        return ifMessageGrayConfigPresent(MessageGrayConfig::getIgnoredTags, new ArrayList<>());
    }

    public void setIgnoredTags(List<String> ignoredTags) {
        throw new UnsupportedOperationException();
    }

    public FilterSide getFilterSide() {
        return ifMessageGrayConfigPresent(MessageGrayConfig::getFilterSide, FilterSide.CLIENT);
    }

    public void setFilterSide(FilterSide filterSide) {
        throw new UnsupportedOperationException();
    }

    public boolean isConsumeNonBaselineMessage() {
        return ifMessageGrayConfigPresent(MessageGrayConfig::isConsumeNonBaselineMessage, false);
    }

    public void setConsumeNonBaselineMessage(boolean consumeNonBaselineMessage) {
        throw new UnsupportedOperationException();
    }

    private <T> T ifMessageGrayConfigPresent(Function<MessageGrayConfig, T> consumer, T defaultValue) {
        MessageGrayConfig messageGrayConfig =
            GovernanceConfigHelper.getMessageGrayConfig(governanceConfigRepository.getGovernanceConfig(), appName);
        if (messageGrayConfig != null) {
            T value = consumer.apply(messageGrayConfig);
            if (value != null) {
                return value;
            }
        }
        return defaultValue;
    }
}
