
package io.github.hyfsy.frame.core.route.governance.zone;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;

import java.util.List;

public class AvailabilityZoneServerPredicate implements ServerPredicate {

    private final AvailabilityZoneManager availabilityZoneManager;

    public AvailabilityZoneServerPredicate(AvailabilityZoneManager availabilityZoneManager) {
        this.availabilityZoneManager = availabilityZoneManager;
    }

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {
        return availabilityZoneManager.filterServers(serviceId, servers);
    }
}
