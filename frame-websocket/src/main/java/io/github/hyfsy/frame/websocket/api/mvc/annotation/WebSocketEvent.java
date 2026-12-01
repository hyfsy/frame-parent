
package io.github.hyfsy.frame.websocket.api.mvc.annotation;

import java.lang.annotation.*;

import io.github.hyfsy.frame.websocket.api.mvc.WebSocketEventHandler;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface WebSocketEvent {
    Class<? extends WebSocketEventHandler> handler();
}
