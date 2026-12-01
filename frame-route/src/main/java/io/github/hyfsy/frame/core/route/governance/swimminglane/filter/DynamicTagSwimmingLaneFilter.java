
package io.github.hyfsy.frame.core.route.governance.swimminglane.filter;

import java.util.List;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.swimminglane.RestDynamicConditionMatcher;
import io.github.hyfsy.frame.core.route.governance.swimminglane.RestDynamicConditionMatcherV2;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.DynamicRouteRequest;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

public class DynamicTagSwimmingLaneFilter extends AbstractSwimmingLaneFilter {

    @Autowired
    private RequestContextProvider requestContextProvider;
    @Autowired(required = false)
    private RestDynamicConditionMatcher restDynamicConditionMatcher;
    @Autowired(required = false)
    private RestDynamicConditionMatcherV2 restDynamicConditionMatcherV2;

    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        FilterChain chain) {
        // 硬编码动态匹配-优先
        SwimmingLane dynamicMatchedSwimmingLane = chooseSwimmingLaneByDynamicMatch(swimmingLaneConfig);
        if (dynamicMatchedSwimmingLane != null) {
            boolean filtered = innerFilterServersBySpecified(dynamicMatchedSwimmingLane, swimmingLaneConfig, servers);
            if (filtered) {
                return true;
            }
        }
        return chain.doFilter(serviceId, swimmingLaneConfig, servers);
    }

    private SwimmingLane chooseSwimmingLaneByDynamicMatch(SwimmingLaneConfig swimmingLaneConfig) {

        if (restDynamicConditionMatcher != null) {
            // 动态匹配泳道
            boolean dynamicMatched = restDynamicConditionMatcher.match(requestContextProvider);
            if (dynamicMatched) {
                String dynamicTag = restDynamicConditionMatcher.getDynamicTag(requestContextProvider);
                if (StringUtils.hasText(dynamicTag)) {
                    return swimmingLaneConfig.getSwimmingLaneByTag(dynamicTag);
                }
            }
        } else if (restDynamicConditionMatcherV2 != null) {
            // 动态匹配泳道
            RouteRequest request = new DynamicRouteRequest(requestContextProvider);
            boolean dynamicMatched = restDynamicConditionMatcherV2.match(request);
            if (dynamicMatched) {
                String dynamicTag = restDynamicConditionMatcherV2.getDynamicTag(request);
                if (StringUtils.hasText(dynamicTag)) {
                    return swimmingLaneConfig.getSwimmingLaneByTag(dynamicTag);
                }
            }
        }

        return null;
    }
}
