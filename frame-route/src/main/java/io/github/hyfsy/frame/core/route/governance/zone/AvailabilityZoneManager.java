
package io.github.hyfsy.frame.core.route.governance.zone;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigHelper;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.governance.GovernanceConstants;

public class AvailabilityZoneManager {

    private final GovernanceConfigRepository governanceConfigRepository;
    private final ServiceMetadata            serviceMetadata;

    public AvailabilityZoneManager(GovernanceConfigRepository governanceConfigRepository,
        ServiceMetadata serviceMetadata) {
        this.governanceConfigRepository = governanceConfigRepository;
        this.serviceMetadata = serviceMetadata;
    }

    public List<Server> filterServers(String serviceId, List<Server> servers) {

        AvailabilityZoneConfig availabilityZoneConfig = GovernanceConfigHelper
            .getAvailabilityZoneConfig(governanceConfigRepository.getGovernanceConfig(), serviceId);
        if (availabilityZoneConfig == null || !availabilityZoneConfig.isEnabled()) {
            return servers;
        }

        String zone = getLocalZone();
        List<Server> matchedServers = filterServersByZone(servers, zone);
        double ratio = availabilityZoneConfig.getRatio();
        boolean reachRatio = ((double)matchedServers.size() / servers.size()) >= (ratio / 100);
        if (reachRatio) {
            return matchedServers;
        }
        return servers;
    }

    public String getLocalZone() {
        return serviceMetadata.getMetadata(GovernanceConstants.ZONE);
    }

    public List<Server> filterServersByZone(List<Server> servers, String zone) {
        List<Server> matchedServers = new ArrayList<>();
        for (Server server : servers) {
            if (Objects.equals(zone, server.getMetadata().get(GovernanceConstants.ZONE))) {
                matchedServers.add(server);
            }
        }
        return matchedServers;
    }
}
