
package io.github.hyfsy.frame.websocket.mvc.config;

import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

public class AnnotationWebSocketConfigurer implements WebSocketConfigurer {

    private final AnnotationWebSocketHandlerRegister register;

    public AnnotationWebSocketConfigurer(AnnotationWebSocketHandlerRegister register) {
        this.register = register;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        register.register(registry);
    }
}
