
package io.github.hyfsy.frame.core.route.governance.message;

import java.util.ArrayList;
import java.util.List;

public class MessageGrayConfig {

    private boolean enabled = true;
    // 另一种方式：从当前topic拿到所有消费者组，解析拿到所有的灰度标，自动设置，也支持手动配置，但存在不及时更新的问题，不推荐
    private List<String> ignoredTags;
    private FilterSide filterSide = FilterSide.CLIENT;
    private boolean consumeNonBaselineMessage = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public List<String> getIgnoredTags() {
        if (ignoredTags == null) {
            ignoredTags = new ArrayList<>();
        }
        return ignoredTags;
    }

    public void setIgnoredTags(List<String> ignoredTags) {
        this.ignoredTags = ignoredTags;
    }

    public FilterSide getFilterSide() {
        return filterSide;
    }

    public void setFilterSide(FilterSide filterSide) {
        this.filterSide = filterSide;
    }

    public boolean isConsumeNonBaselineMessage() {
        return consumeNonBaselineMessage;
    }

    public void setConsumeNonBaselineMessage(boolean consumeNonBaselineMessage) {
        this.consumeNonBaselineMessage = consumeNonBaselineMessage;
    }
}
