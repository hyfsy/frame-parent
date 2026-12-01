
package io.github.hyfsy.frame.websocket.api.mvc;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

public class WebSocketRequest {

    private final ServiceWebSocketSession session;
    private final WebSocketMessageV1 message;

    public WebSocketRequest(ServiceWebSocketSession session, WebSocketMessageV1 message) {
        this.session = session;
        this.message = message;
    }

    public ServiceWebSocketSession getSession() {
        return session;
    }

    public WebSocketMessageV1 getMessage() {
        return message;
    }
}
