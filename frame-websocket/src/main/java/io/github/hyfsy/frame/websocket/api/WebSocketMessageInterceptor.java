
package io.github.hyfsy.frame.websocket.api;

public interface WebSocketMessageInterceptor {
    WebSocketMessageV1 intercept(WebSocketMessageV1 message, Stage stage);
}
