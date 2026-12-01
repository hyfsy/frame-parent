
package io.github.hyfsy.frame.websocket.gateway;

import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

import reactor.core.publisher.Mono;

public interface GatewayWebSocketSession extends ServiceWebSocketSession {

    @Override
    WebSocketSession getRawSession();

    // @Nullable
    // WebSocketSession getUpstreamSession();

    @Override
    Mono<Void> send(WebSocketMessageV1 message);

    @Override
    Mono<Void> close();

    @Override
    Mono<Void> close(CloseStatus status);

    String getServiceId();

    void touch();

    long getLastAccessedTime();

    void invalidate();

    boolean isInvalid();
}
