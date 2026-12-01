

package io.github.hyfsy.frame.core.route.governance;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author hyf
 * @since 1.0.0
 */
public class ServerPredicateManager {

    @Autowired(required = false)
    private List<ServerPredicate> serverPredicates = new ArrayList<>();

    public List<Server> filter(String serviceId, List<Server> servers) {
        List<Server> filteredServers = new ArrayList<>(servers);
        // v1
        filteredServers = filter(filteredServers);
        // v2
        for (ServerPredicate serverPredicate : serverPredicates) {
            filteredServers = serverPredicate.filter(serviceId, filteredServers);
        }
        return filteredServers;
    }

    @Deprecated
    public List<Server> filter(List<Server> servers) {
        if (CollectionUtils.isEmpty(serverPredicates)) {
            return servers;
        }
        List<Server> results = new ArrayList<>(servers);
        for (ServerPredicate serverPredicate : serverPredicates) {
            List<Server> temp = new ArrayList<>(results);
            temp.removeIf(server -> !serverPredicate.apply(server));
            if (temp.isEmpty()) {
                serverPredicate.fallback(results);
            } else {
                results = temp;
            }
        }
        return results;
    }

    @Deprecated
    public boolean apply(Server server) {
        for (ServerPredicate serverPredicate : serverPredicates) {
            boolean success = serverPredicate.apply(server);
            if (!success) {
                return false;
            }
        }
        return true;
    }
}
