
package io.github.hyfsy.frame.websocket.gateway;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

import reactor.core.publisher.Mono;

public interface SwitchFunction {
    Mono<ServiceWebSocketSession> webSocketSessionInitializer();

    default void onInitializeError(Throwable t) {
        Loggers.WEBSOCKET.error("Switch websocket session initialize failed", t);
    }

    default void onSwitchError(Throwable t) {
        onInitializeError(t);
    }

    default void onInitializeSuccess(ServiceWebSocketSession upstreamSession) {}

    default void onSwitchSuccess(ServiceWebSocketSession upstreamSession) {
        onInitializeSuccess(upstreamSession);
    }

}
