

package io.github.hyfsy.frame.core.route.ribbon;

import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
import com.google.common.base.Optional;
import com.netflix.client.config.IClientConfig;
import com.netflix.loadbalancer.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @deprecated {@link GovernanceLoadBalancerRule}
 */
@Deprecated
public class RouteZoneAvoidanceRule extends ZoneAvoidanceRule {

    private CompositePredicate compositePredicate;
    private RouteZoneAvoidanceRulePredicate routeZoneAvoidanceRulePredicate;
    private ServerPredicateManager          serverPredicateManager;

    private RibbonServerWrapper ribbonServerWrapper;

    public RouteZoneAvoidanceRule() {
        super();
    }

    @Deprecated
    @Override
    public void initWithNiwsConfig(IClientConfig clientConfig) {
        routeZoneAvoidanceRulePredicate = new RouteZoneAvoidanceRulePredicate(this, clientConfig);
        AvailabilityPredicate availabilityPredicate = new AvailabilityPredicate(this, clientConfig);
        compositePredicate =
            CompositePredicate.withPredicates(routeZoneAvoidanceRulePredicate, availabilityPredicate).build();
    }

    @Override
    public Server choose(Object key) {

        ILoadBalancer lb = this.getLoadBalancer();

        List<Server> allServers = lb.getAllServers();

        allServers = filter(allServers);

        Optional<Server> server = this.getPredicate().chooseRoundRobinAfterFiltering(allServers, key);
        return server.isPresent() ? server.get() : null;
    }

    public void setServerPredicateManager(ServerPredicateManager serverPredicateManager) {
        this.serverPredicateManager = serverPredicateManager;
    }

    public void setRibbonServerWrapper(RibbonServerWrapper ribbonServerWrapper) {
        this.ribbonServerWrapper = ribbonServerWrapper;
    }

    @Override
    public AbstractServerPredicate getPredicate() {
        return super.getPredicate();
        // return compositePredicate;
    }

    @Deprecated
    public RouteZoneAvoidanceRulePredicate getRouteZoneAvoidanceRulePredicate() {
        return routeZoneAvoidanceRulePredicate;
    }

    protected List<Server> filter(List<Server> allServers) {
        List<io.github.hyfsy.frame.core.route.Server> servers =
            allServers.stream().map(ribbonServerWrapper::wrap).collect(Collectors.toList());
        List<io.github.hyfsy.frame.core.route.Server> results = serverPredicateManager.filter(servers);
        return results.stream().map(ribbonServerWrapper::unwrap).collect(Collectors.toList());
    }
}
