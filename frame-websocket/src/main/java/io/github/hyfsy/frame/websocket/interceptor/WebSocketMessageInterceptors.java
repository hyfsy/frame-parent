
package io.github.hyfsy.frame.websocket.interceptor;

import java.util.List;

import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

public class WebSocketMessageInterceptors {

    private final List<WebSocketMessageInterceptor> messageInterceptors;

    public WebSocketMessageInterceptors(List<WebSocketMessageInterceptor> messageInterceptors) {
        this.messageInterceptors = messageInterceptors;
    }

    public WebSocketMessageV1 interceptMessage(WebSocketMessageV1 message, Stage stage) {
        if (!CollectionUtils.isEmpty(messageInterceptors)) {
            for (WebSocketMessageInterceptor messageInterceptor : messageInterceptors) {
                message = messageInterceptor.intercept(message, stage);
            }
        }
        return message;
    }
}
