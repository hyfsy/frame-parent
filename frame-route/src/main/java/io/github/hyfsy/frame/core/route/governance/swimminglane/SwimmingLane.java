
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.ArrayList;
import java.util.List;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class SwimmingLane {

    private String tag;
    private List<SwimmingLaneRule> rules;
    private boolean enableRules = true; // 启用流量规则
    // 满足规则的走对应的tag，否则根据流量比例走
    private int ratio; // 流量比例
    private String fallbackTag;
    private int priority;

    // ext

    private long id;
    private String name;
    private boolean keepTransfer = true; // 链路传递
    private long groupId;
    private String regionId;
    private String namespace;

    public boolean hasRules() {
        return !CollectionUtils.isEmpty(rules) && enableRules;
    }

    /**
     * @deprecated {@link #match(RouteRequest)}
     */
    @Deprecated
    public boolean match(RequestContextProvider requestContextProvider) {
        if (!hasRules()) {
            return true; // 无规则，默认匹配
        }

        for (SwimmingLaneRule rule : rules) {
            boolean match = rule.match(requestContextProvider);
            // any
            if (match) {
                return true;
            }
        }
        return false;
    }

    public boolean match(RouteRequest request) {
        if (!hasRules()) {
            return true; // 无规则，默认匹配
        }

        for (SwimmingLaneRule rule : rules) {
            boolean match = rule.match(request);
            // any
            if (match) {
                return true;
            }
        }
        return false;
    }

    public String getTag() {
        return tag;
    }

    public void setTag(String tag) {
        this.tag = tag;
    }

    public List<SwimmingLaneRule> getRules() {
        if (rules == null) {
            rules = new ArrayList<>();
        }
        return rules;
    }

    public void setRules(List<SwimmingLaneRule> rules) {
        this.rules = rules;
    }

    public boolean isEnableRules() {
        return enableRules;
    }

    public void setEnableRules(boolean enableRules) {
        this.enableRules = enableRules;
    }

    public int getRatio() {
        return ratio;
    }

    public void setRatio(int ratio) {
        this.ratio = ratio;
    }

    public String getFallbackTag() {
        return fallbackTag;
    }

    public void setFallbackTag(String fallbackTag) {
        this.fallbackTag = fallbackTag;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }
}
