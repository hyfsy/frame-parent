

package io.github.hyfsy.frame.core.route.ribbon;

import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
import com.netflix.client.config.IClientConfig;
import com.netflix.loadbalancer.IRule;
import com.netflix.loadbalancer.PredicateKey;
import com.netflix.loadbalancer.Server;
import com.netflix.loadbalancer.ZoneAvoidancePredicate;

import javax.annotation.Nullable;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Deprecated
public class RouteZoneAvoidanceRulePredicate extends ZoneAvoidancePredicate {

    private ServerPredicateManager serverPredicateManager;
    private RibbonServerWrapper    ribbonServerWrapper;

    public RouteZoneAvoidanceRulePredicate(IRule rule, IClientConfig clientConfig) {
        super(rule, clientConfig);
    }

    @Override
    public boolean apply(@Nullable PredicateKey input) {
        boolean enabled = super.apply(input);
        if (!enabled) {
            return false;
        }

        return apply(input.getServer());
    }

    public boolean apply(Server server) {
        return serverPredicateManager.apply(ribbonServerWrapper.wrap(server));
    }

    public void setServerPredicateManager(ServerPredicateManager serverPredicateManager) {
        this.serverPredicateManager = serverPredicateManager;
    }

    public void setRibbonServerWrapper(RibbonServerWrapper ribbonServerWrapper) {
        this.ribbonServerWrapper = ribbonServerWrapper;
    }
}
