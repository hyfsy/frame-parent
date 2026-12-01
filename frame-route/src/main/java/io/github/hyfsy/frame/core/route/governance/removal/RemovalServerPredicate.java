
package io.github.hyfsy.frame.core.route.governance.removal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;

public class RemovalServerPredicate implements ServerPredicate {

    @Autowired(required = false)
    private RemovalStrategy removalStrategy = new DefaultRemovalStrategy();

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {

        List<Server> needRemoveServers = new ArrayList<>();

        for (Server server : servers) {
            if (removalStrategy.needRemove(serviceId, server)) {
                needRemoveServers.add(server);
            }
        }

        if (!CollectionUtils.isEmpty(needRemoveServers) && !Objects.equals(servers.size(), needRemoveServers.size())) {
            servers.removeAll(needRemoveServers);
        }

        return servers;
    }

}
