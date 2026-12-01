
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.net.URI;
import java.util.List;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.governance.condtion.ConditionMode;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class SwimmingLaneRule {

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private String frameType; // springcloud/dubbo
    private List<String> paths; // 可选
    private ConditionMode conditionMode = ConditionMode.ALL;
    private List<SwimmingLaneRestRuleItem> restItems; // rest条件列表
    private int priority;

    /**
     * @deprecated {@link #match(RouteRequest)}
     */
    @Deprecated
    public boolean match(RequestContextProvider requestContextProvider) {

        // 规则无配置，默认不匹配
        if (CollectionUtils.isEmpty(paths) && CollectionUtils.isEmpty(restItems)) {
            return false;
        }

        if (!CollectionUtils.isEmpty(paths)) {
            // path check
            URI uri = requestContextProvider.getURI();
            if (uri != null) {
                String uriPath = uri.getPath();
                boolean matchPath = false;
                for (String path : paths) {
                    if (pathMatcher.match(path, uriPath)) {
                        matchPath = true;
                        break;
                    }
                }
                if (!matchPath) {
                    return false;
                }
            }
        }

        if (CollectionUtils.isEmpty(restItems)) {
            return true; // 无规则，默认匹配
        }

        boolean matched = false;

        for (SwimmingLaneRestRuleItem condition : restItems) {

            boolean conditionMatched = condition.match(requestContextProvider);

            matched |= conditionMatched;

            if (conditionMatched && conditionMode == ConditionMode.ANY) {
                return true;
            } else if (!conditionMatched && conditionMode == ConditionMode.ALL) {
                return false;
            }
        }

        return matched;
    }

    public boolean match(RouteRequest request) {

        // 规则无配置，默认不匹配
        if (CollectionUtils.isEmpty(paths) && CollectionUtils.isEmpty(restItems)) {
            return false;
        }

        if (!CollectionUtils.isEmpty(paths)) {
            // path check
            URI uri = request.getURI();
            if (uri != null) {
                String uriPath = uri.getPath();
                boolean matchPath = false;
                for (String path : paths) {
                    if (pathMatcher.match(path, uriPath)) {
                        matchPath = true;
                        break;
                    }
                }
                if (!matchPath) {
                    return false;
                }
            }
        }

        if (CollectionUtils.isEmpty(restItems)) {
            return true; // 无规则，默认匹配
        }

        boolean matched = false;

        for (SwimmingLaneRestRuleItem condition : restItems) {

            boolean conditionMatched = condition.match(request);

            matched |= conditionMatched;

            if (conditionMatched && conditionMode == ConditionMode.ANY) {
                return true;
            } else if (!conditionMatched && conditionMode == ConditionMode.ALL) {
                return false;
            }
        }

        return matched;
    }

    public List<String> getPaths() {
        return paths;
    }

    public void setPaths(List<String> paths) {
        this.paths = paths;
    }

    public ConditionMode getConditionMode() {
        return conditionMode;
    }

    public void setConditionMode(ConditionMode conditionMode) {
        this.conditionMode = conditionMode;
    }

    public List<SwimmingLaneRestRuleItem> getRestItems() {
        return restItems;
    }

    public void setRestItems(List<SwimmingLaneRestRuleItem> restItems) {
        this.restItems = restItems;
    }

    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }
}
