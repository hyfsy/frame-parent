

package io.github.hyfsy.frame.api.docs.swagger;

import org.springframework.cloud.gateway.route.Route;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.core.Ordered;

import reactor.core.publisher.Flux;

/**
 * gateway路由增加排序支持
 *
 * @author hyf
 * @since 1.0.0
 */
public class OrderedRouteLocator implements RouteLocator, Ordered {

    private final RouteLocator delegate;
    private final int order;

    public OrderedRouteLocator(RouteLocator delegate, int order) {
        this.delegate = delegate;
        this.order = order;
    }

    @Override
    public Flux<Route> getRoutes() {
        return delegate.getRoutes();
    }

    @Override
    public int getOrder() {
        return order;
    }
}
