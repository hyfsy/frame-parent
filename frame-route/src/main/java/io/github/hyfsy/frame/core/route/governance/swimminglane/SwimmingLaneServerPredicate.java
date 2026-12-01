
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;

import java.util.ArrayList;
import java.util.List;

public class SwimmingLaneServerPredicate implements ServerPredicate {

    private final SwimmingLaneFlowManager swimmingLaneFlowManager;

    public SwimmingLaneServerPredicate(SwimmingLaneFlowManager swimmingLaneFlowManager) {
        this.swimmingLaneFlowManager = swimmingLaneFlowManager;
    }

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {
        List<Server> filterServers = new ArrayList<>(servers);
        swimmingLaneFlowManager.filterServers(serviceId, filterServers);
        return filterServers;
    }
}
