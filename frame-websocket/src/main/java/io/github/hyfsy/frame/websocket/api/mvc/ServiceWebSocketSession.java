
package io.github.hyfsy.frame.websocket.api.mvc;

import java.io.IOException;
import java.util.Map;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;

public interface ServiceWebSocketSession {

    String getId();

    WebSocketSession getRawSession();

    Map<String, Object> getAttributes();

    void send(WebSocketMessageV1 message) throws IOException;

    void close() throws IOException;

    void close(CloseStatus status) throws IOException;
}
