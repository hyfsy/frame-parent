
package io.github.hyfsy.frame.websocket.api.mvc;

import org.springframework.web.socket.WebSocketHandler;

public interface WebSocketHandlerDecorator {

    WebSocketHandler decorate(WebSocketHandler webSocketHandler);

}
