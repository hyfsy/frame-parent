
package io.github.hyfsy.frame.core.route.governance.swimminglane.filter;

import java.util.List;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLane;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;

public class BaselineSwimmingLaneFilter extends AbstractSwimmingLaneFilter {
    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        FilterChain chain) {

        SwimmingLane baseSwimmingLane = swimmingLaneConfig.getSwimmingLaneByTag(RouteConstant.TAG_BASE);
        if (baseSwimmingLane == null) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }

        List<Server> filteredServers = filterServersByTag(servers, baseSwimmingLane.getTag());
        if (!filteredServers.isEmpty()) {
            servers.retainAll(filteredServers);
        } else {
            servers.clear(); // 兜底基线，非基线服务全部清空
        }
        return true;
    }
}
