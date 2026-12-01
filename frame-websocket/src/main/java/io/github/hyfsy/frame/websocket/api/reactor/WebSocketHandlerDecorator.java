
package io.github.hyfsy.frame.websocket.api.reactor;

import org.springframework.web.reactive.socket.WebSocketHandler;

public interface WebSocketHandlerDecorator {

    WebSocketHandler decorate(WebSocketHandler webSocketHandler);

}
