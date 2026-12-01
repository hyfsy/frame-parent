
package io.github.hyfsy.frame.websocket.reactor.session;

import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.reactor.interceptor.ServiceWebSocketMessageInterceptors;

import reactor.core.publisher.Mono;

public class ClientWebSocketSession extends AbstractServiceWebSocketSession {

    public ClientWebSocketSession(WebSocketSession session, WebSocketMessageCodec<WebSocketMessage> codec,
                                  ServiceWebSocketMessageInterceptors messageInterceptors) {
        super(session, codec, messageInterceptors);
    }

    @Override
    public Mono<Void> send(WebSocketMessageV1 message) {
        return send(message, Stage.CLIENT_SEND);
    }

}
