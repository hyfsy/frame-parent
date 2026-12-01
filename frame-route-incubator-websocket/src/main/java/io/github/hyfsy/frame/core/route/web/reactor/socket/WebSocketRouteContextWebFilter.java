
package io.github.hyfsy.frame.core.route.web.reactor.socket;

import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebFilter;

import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebRequest;
import reactor.core.publisher.Mono;

public class WebSocketRouteContextWebFilter implements WebSocketWebFilter {
    @Override
    public Mono<Void> filter(WebSocketWebRequest request, WebSocketFilterChain chain) {
        RouteContext.get().setRequest(request);
        RouteDataBinder.bind(k -> request.getMessage().getHeaders().get(k));
        return chain.filter(request).doFinally(e -> RouteDataBinder.unbind());
    }

}
