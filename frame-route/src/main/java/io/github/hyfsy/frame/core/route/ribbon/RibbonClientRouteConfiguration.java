

package io.github.hyfsy.frame.core.route.ribbon;

import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.netflix.ribbon.PropertiesFactory;
import org.springframework.cloud.netflix.ribbon.RibbonClientConfiguration;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.context.annotation.Bean;

import com.netflix.loadbalancer.IRule;

/**
 * @author hyf
 * @since 1.0.0
 */
// @Configuration
@AutoConfigureBefore(RibbonClientConfiguration.class)
public class RibbonClientRouteConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public IRule ribbonRule(ServerPredicateManager serverPredicateManager, RibbonServerWrapper ribbonServerWrapper,
                            SpringClientFactory springClientFactory, PropertiesFactory propertiesFactory) {
        return new GovernanceLoadBalancerRule(serverPredicateManager, ribbonServerWrapper, springClientFactory,
            propertiesFactory);
    }

    // @RibbonClientName
    // private String serviceId = "client";
    //
    // @Autowired
    // private PropertiesFactory propertiesFactory;
    //
    // @Autowired
    // private ServerPredicateManager serverPredicateManager;
    //
    // @Autowired
    // private RibbonServerWrapper ribbonServerWrapper;

    // @Bean
    // @ConditionalOnMissingBean
    // public IRule ribbonRule(IClientConfig config) {
    // if (this.propertiesFactory.isSet(IRule.class, serviceId)) {
    // return this.propertiesFactory.get(IRule.class, config, serviceId);
    // }
    //
    // RouteZoneAvoidanceRule routeZoneAvoidanceRule = new RouteZoneAvoidanceRule();
    // routeZoneAvoidanceRule.setServerPredicateManager(serverPredicateManager);
    // routeZoneAvoidanceRule.setRibbonServerWrapper(ribbonServerWrapper);
    // routeZoneAvoidanceRule.initWithNiwsConfig(config);
    //
    // RouteZoneAvoidanceRulePredicate discoveryEnabledPredicate =
    // routeZoneAvoidanceRule.getRouteZoneAvoidanceRulePredicate();
    // discoveryEnabledPredicate.setServerPredicateManager(serverPredicateManager);
    // discoveryEnabledPredicate.setRibbonServerWrapper(ribbonServerWrapper);
    //
    // return routeZoneAvoidanceRule;
    // }
}
