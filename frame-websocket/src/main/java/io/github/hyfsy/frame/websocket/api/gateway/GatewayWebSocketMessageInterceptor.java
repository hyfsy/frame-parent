
package io.github.hyfsy.frame.websocket.api.gateway;

import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;
import io.github.hyfsy.frame.websocket.gateway.GatewayWebSocketSession;
import org.springframework.lang.Nullable;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketMessageInterceptor;

public interface GatewayWebSocketMessageInterceptor extends ServiceWebSocketMessageInterceptor {

    WebSocketMessageV1 intercept(@Nullable GatewayWebSocketSession session, WebSocketMessageV1 message, Stage stage);

    @Override
    default WebSocketMessageV1 intercept(ServiceWebSocketSession session, WebSocketMessageV1 message, Stage stage) {
        if (session == null || session instanceof GatewayWebSocketSession) {
            return intercept((GatewayWebSocketSession)session, message, stage);
        }
        return message;
    }

}
