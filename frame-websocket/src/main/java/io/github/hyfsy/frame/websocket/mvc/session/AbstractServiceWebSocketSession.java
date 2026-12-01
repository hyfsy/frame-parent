
package io.github.hyfsy.frame.websocket.mvc.session;

import java.io.IOException;
import java.util.Map;

import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketSession;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.mvc.interceptor.ServiceWebSocketMessageInterceptors;

public abstract class AbstractServiceWebSocketSession implements ServiceWebSocketSession {

    private final WebSocketSession session;
    private final WebSocketMessageCodec<WebSocketMessage<?>> codec;
    private final ServiceWebSocketMessageInterceptors messageInterceptors;

    public AbstractServiceWebSocketSession(WebSocketSession session, WebSocketMessageCodec<WebSocketMessage<?>> codec,
                                           ServiceWebSocketMessageInterceptors messageInterceptors) {
        this.session = session;
        this.codec = codec;
        this.messageInterceptors = messageInterceptors;
    }

    @Override
    public String getId() {
        return session.getId();
    }

    @Override
    public WebSocketSession getRawSession() {
        return session;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return session.getAttributes();
    }

    @Override
    public void close() throws IOException {
        close(CloseStatus.NORMAL);
    }

    @Override
    public void close(CloseStatus closeStatus) throws IOException {
        session.close(closeStatus);
    }

    protected void send(WebSocketMessageV1 message, Stage stage) throws IOException {
        message = messageInterceptors.interceptMessage(this, message, stage);
        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("Send message: " + message);
        }
        session.sendMessage(codec.encode(message, null));
    }
}