
package io.github.hyfsy.frame.core.route;

import org.springframework.util.CollectionUtils;

import java.util.List;

public abstract class AbstractServerPredicate implements ServerPredicate {

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {

        if (CollectionUtils.isEmpty(servers)) {
            return servers;
        }

        List<Server> matchedServers = filterServers(servers);

        // 没有匹配服务的情况
        if (CollectionUtils.isEmpty(matchedServers)) {
            if (!emptyProtect()) {
                servers.clear();
            }
            return servers;
        }

        // 有匹配服务的情况，过滤出匹配的
        servers.retainAll(matchedServers);

        return servers;
    }

    protected abstract List<Server> filterServers(List<Server> servers);

    protected boolean emptyProtect() {
        return true;
    }
}
