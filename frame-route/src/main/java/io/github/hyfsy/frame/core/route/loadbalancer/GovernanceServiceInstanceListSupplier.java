
package io.github.hyfsy.frame.core.route.loadbalancer;

import java.util.List;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.loadbalancer.core.DelegatingServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;

import io.github.hyfsy.frame.core.route.discovery.client.RouteServiceInstanceFilter;

import reactor.core.publisher.Flux;

public class GovernanceServiceInstanceListSupplier extends DelegatingServiceInstanceListSupplier {

    private final RouteServiceInstanceFilter routeServiceInstanceFilter;

    public GovernanceServiceInstanceListSupplier(RouteServiceInstanceFilter routeServiceInstanceFilter,
                                                 ServiceInstanceListSupplier delegate) {
        super(delegate);
        this.routeServiceInstanceFilter = routeServiceInstanceFilter;
    }

    @Override
    public Flux<List<ServiceInstance>> get() {
        return getDelegate().get().map(this::filteredByServerPredicate);
    }

    private List<ServiceInstance> filteredByServerPredicate(List<ServiceInstance> serviceInstances) {
        return routeServiceInstanceFilter.filter(getServiceId(), serviceInstances);
    }
}
