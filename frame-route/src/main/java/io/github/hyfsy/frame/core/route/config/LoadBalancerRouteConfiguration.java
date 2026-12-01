
package io.github.hyfsy.frame.core.route.config;

import io.github.hyfsy.frame.core.route.loadbalancer.LoadbalancerRouteClientsConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClients;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(value = "spring.cloud.loadbalancer.enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(ServiceInstanceListSupplier.class)
@ConditionalOnMissingClass("com.netflix.loadbalancer.Server")
@LoadBalancerClients(defaultConfiguration = LoadbalancerRouteClientsConfiguration.class)
public class LoadBalancerRouteConfiguration {

}
