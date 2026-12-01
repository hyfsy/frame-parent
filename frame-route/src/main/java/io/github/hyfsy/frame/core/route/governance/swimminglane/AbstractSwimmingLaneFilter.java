
package io.github.hyfsy.frame.core.route.governance.swimminglane;

import java.util.List;

import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.core.route.Server;

public abstract class AbstractSwimmingLaneFilter implements SwimmingLaneFilter {

    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
        FilterChain chain) {

        List<Server> matchedServers = filterServers(serviceId, swimmingLaneConfig, servers);

        // 没有匹配服务的情况
        if (CollectionUtils.isEmpty(matchedServers)) {
            if (emptyProtect()) {
                return chain.doFilter(serviceId, swimmingLaneConfig, servers);
            } else {
                servers.clear();
                return true;
            }
        }

        // 有匹配服务的情况，过滤出匹配的
        servers.retainAll(matchedServers);

        // 过滤完后是否向下传递
        if (continuation()) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }

        return true;
    }

    protected abstract List<Server> filterServers(String serviceId, SwimmingLaneConfig swimmingLaneConfig,
        List<Server> servers);

    protected boolean emptyProtect() {
        return true;
    }

    protected boolean continuation() {
        return true;
    }
}
