
package io.github.hyfsy.frame.websocket.api.reactor;

import java.util.Map;

import org.springframework.web.reactive.socket.CloseStatus;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

import reactor.core.publisher.Mono;

public interface ServiceWebSocketSession {

    String getId();

    WebSocketSession getRawSession();

    Map<String, Object> getAttributes();

    Mono<Void> send(WebSocketMessageV1 message);

    Mono<Void> close();

    Mono<Void> close(CloseStatus status);
}
