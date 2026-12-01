package io.github.hyfsy.frame.websocket.api.reactor;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import org.springframework.lang.Nullable;

public interface ServiceWebSocketMessageInterceptor extends WebSocketMessageInterceptor {

    WebSocketMessageV1 intercept(@Nullable ServiceWebSocketSession session, WebSocketMessageV1 message, Stage stage);

    @Override
    default WebSocketMessageV1 intercept(WebSocketMessageV1 message, Stage stage) {
        return message;
    }
}
