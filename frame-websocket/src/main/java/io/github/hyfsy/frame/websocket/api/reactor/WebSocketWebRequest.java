
package io.github.hyfsy.frame.websocket.api.reactor;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

public class WebSocketWebRequest {

    private final ServiceWebSocketSession session;
    private final WebSocketMessageV1 message;

    public WebSocketWebRequest(ServiceWebSocketSession session, WebSocketMessageV1 message) {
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
