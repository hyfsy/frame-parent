
package io.github.hyfsy.frame.websocket.reactor.session;

import java.util.Map;

import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;
import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.reactor.interceptor.ServiceWebSocketMessageInterceptors;

import reactor.core.publisher.Mono;

public abstract class AbstractServiceWebSocketSession implements ServiceWebSocketSession {

    private final WebSocketSession session;
    private final WebSocketMessageCodec<WebSocketMessage> codec;
    private final ServiceWebSocketMessageInterceptors messageInterceptors;

    public AbstractServiceWebSocketSession(WebSocketSession session, WebSocketMessageCodec<WebSocketMessage> codec,
        ServiceWebSocketMessageInterceptors messageInterceptors) {
        this.session = session;
        this.codec = codec;
        this.messageInterceptors = messageInterceptors;
    }

    @Override
    public String getId() {
        return session.getId();
    }

    @Override
    public WebSocketSession getRawSession() {
        return session;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return session.getAttributes();
    }

    @Override
    public Mono<Void> close() {
        return close(CloseStatus.NORMAL);
    }

    @Override
    public Mono<Void> close(CloseStatus closeStatus) {
        return session.close(closeStatus);
    }

    protected Mono<Void> send(WebSocketMessageV1 message, Stage stage) {
        message = messageInterceptors.interceptMessage(this, message, stage);
        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("Send message: " + message);
        }
        return session.send(Mono.just(codec.encode(message, session.bufferFactory())));
    }
}