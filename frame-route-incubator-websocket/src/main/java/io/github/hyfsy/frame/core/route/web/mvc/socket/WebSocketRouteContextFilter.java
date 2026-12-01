
package io.github.hyfsy.frame.core.route.web.mvc.socket;

import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketFilter;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketRequest;

public class WebSocketRouteContextFilter implements WebSocketFilter {
    @Override
    public void filter(WebSocketRequest request, WebSocketFilterChain chain)
        throws Exception {
        RouteContext.get().setRequest(request);
        RouteDataBinder.bind(k -> request.getMessage().getHeaders().get(k));
        try {
            chain.doFilter(request);
        } finally {
            RouteDataBinder.unbind();
        }
    }
}
