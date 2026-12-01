
package io.github.hyfsy.frame.core.route.governance.lossless.warmup;

import java.util.List;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;

public class WarmupServerPredicate implements ServerPredicate {

    private final LosslessWarmupService losslessWarmupService;

    public WarmupServerPredicate(LosslessWarmupService losslessWarmupService) {
        this.losslessWarmupService = losslessWarmupService;
    }

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {
        return losslessWarmupService.filterServers(serviceId, servers);
    }
}
