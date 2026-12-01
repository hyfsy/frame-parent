
package io.github.hyfsy.frame.core.route.gateway;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.springframework.cloud.gateway.filter.headers.HttpHeadersFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ServerWebExchange;

public class RouteHttpHeadersFilter implements HttpHeadersFilter {

    @Override
    public HttpHeaders filter(HttpHeaders input, ServerWebExchange exchange) {
        RouteDataBinder.rebind(input::add);
        return input;
    }
}
