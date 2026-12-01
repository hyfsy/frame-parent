
package io.github.hyfsy.frame.websocket.mvc.session;

import java.io.IOException;

import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.mvc.interceptor.ServiceWebSocketMessageInterceptors;

public class ServerWebSocketSession extends AbstractServiceWebSocketSession {

    public ServerWebSocketSession(WebSocketSession session, WebSocketMessageCodec<WebSocketMessage<?>> codec,
                                  ServiceWebSocketMessageInterceptors messageInterceptors) {
        super(session, codec, messageInterceptors);
    }

    public void send(WebSocketMessageV1 message) throws IOException {
        send(message, Stage.UPSTREAM_SEND);
    }

}
