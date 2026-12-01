
package io.github.hyfsy.frame.core.route.governance.swimminglane.filter;

import java.util.List;

import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;

public class TagSwimmingLaneFilter extends AbstractSwimmingLaneFilter {

    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        FilterChain chain) {

        RouteData routeData = RouteDataBinder.getRouteData();
        // 流量入口，无tag
        if (!StringUtils.hasText(routeData.getTag())) {

            List<SwimmingLane> swimmingLanes = GovernanceConfigHelper.getOrderedSwimmingLanes(swimmingLaneConfig);

            for (SwimmingLane swimmingLane : swimmingLanes) {
                if (swimmingLane.hasRules()) { // 流量入口处仅匹配有规则的
                    boolean filtered = innerFilterServersBySpecified(swimmingLane, swimmingLaneConfig, servers);
                    if (filtered) {
                        return true;
                    }
                }
            }
        }
        // 指定tag的泳道
        else {
            SwimmingLane swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(routeData.getTag());
            if (swimmingLane != null) {
                boolean filtered = innerFilterServersBySpecified(swimmingLane, swimmingLaneConfig, servers);
                if (filtered) {
                    return true;
                }
            }
        }

        return chain.doFilter(serviceId, swimmingLaneConfig, servers);
    }

}
