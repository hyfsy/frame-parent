package io.github.hyfsy.frame.core.route.web;

import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketRequest;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebRequest;

public class WebSocketRequestContextUtils {

    public static WebSocketRequest getWebSocketRequest() {
        return RouteContext.get().getRequest();
    }

    public static WebSocketWebRequest getWebSocketWebRequest() {
        return RouteContext.get().getRequest();
    }
}
