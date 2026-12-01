
package io.github.hyfsy.frame.websocket.interceptor;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.gateway.WebSocketLogger;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;

@Order(Ordered.LOWEST_PRECEDENCE - 1)
public class LoggingWebSocketMessageInterceptor implements WebSocketMessageInterceptor {
    @Override
    public WebSocketMessageV1 intercept(WebSocketMessageV1 message, Stage stage) {
        WebSocketLogger.getInstance().info(stage, "log captured message: {}", message);
        return message;
    }
}
