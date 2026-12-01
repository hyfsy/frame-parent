
package io.github.hyfsy.frame.core.route.governance.swimminglane.filter;

import java.util.List;

import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;

public class StrictModeSwimmingLaneFilter extends AbstractSwimmingLaneFilter {

    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        FilterChain chain) {

        boolean strict = swimmingLaneConfig.isStrict();
        // 严格模式，不能任意切换泳道
        if (!strict) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }

        RouteData routeData = RouteDataBinder.getRouteData();

        SwimmingLane swimmingLane;
        if (!StringUtils.hasText(routeData.getTag())) {
            swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(RouteConstant.TAG_BASE);
        } else {
            swimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(routeData.getTag());
        }

        // 有服务配置无泳道配置
        if (swimmingLane == null) {
            servers.clear(); // 严格模式，无匹配的泳道对象，则直接拒绝所有
        } else {
            List<Server> filteredServers = filterServersByTag(servers, swimmingLane.getTag());
            if (filteredServers.isEmpty()) {
                servers.clear(); // 严格模式，无匹配的服务，则直接拒绝所有
            } else {
                servers.retainAll(filteredServers);
            }
        }

        return true;
    }
}
