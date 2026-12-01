
package io.github.hyfsy.frame.websocket.mvc;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.web.socket.CloseStatus;

import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketChannel;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;
import io.github.hyfsy.frame.websocket.mvc.event.Event;
import io.github.hyfsy.frame.websocket.mvc.event.SessionEventHandler;
import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketSession;

public class DefaultWebSocketChannel implements WebSocketChannel {

    public static final int NORMAL = 0;
    public static final int CLOSING = 1;
    public static final int CLOSED = 2;

    private final Map<String, Object> attributes = new ConcurrentHashMap<>();
    private final ServiceWebSocketSession session;
    private final String service;
    private final String endpoint;
    private final PayloadType defaultPayloadType;
    private final String channelId;
    private final AtomicInteger state = new AtomicInteger(NORMAL);

    public DefaultWebSocketChannel(ServiceWebSocketSession session, String channelId, String service, String endpoint,
        PayloadType defaultPayloadType) {
        this.session = session;
        this.channelId = channelId;
        this.service = service;
        this.endpoint = endpoint;
        this.defaultPayloadType = defaultPayloadType;
    }

    @Override
    public String id() {
        return channelId;
    }

    // @Override
    public String getService() {
        return service;
    }

    // @Override
    public String getEndpoint() {
        return endpoint;
    }

    // @Override
    public PayloadType getDefaultPayloadType() {
        return defaultPayloadType;
    }

    // @Override
    public boolean isClosed() {
        return state.get() == CLOSED;
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public void writeBinary(byte[] bytes) throws IOException {
        writeBinary(bytes, null);
    }

    @Override
    public void writeText(String text) throws IOException {
        writeText(text, null);
    }

    @Override
    public void writeBinary(byte[] bytes, Map<String, String> headers) throws IOException {
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.RESP);
        webSocketMessageV1.setHeaders(headers);
        webSocketMessageV1.setPayloadType(PayloadType.BINARY);
        webSocketMessageV1.setPayload(bytes);
        sendMessage(webSocketMessageV1);
    }

    @Override
    public void writeText(String text, Map<String, String> headers) throws IOException {
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.RESP); // TODO ?
        webSocketMessageV1.setHeaders(headers);
        webSocketMessageV1.setPayloadType(PayloadType.TEXT);
        webSocketMessageV1.setPayload(text);
        sendMessage(webSocketMessageV1);
    }

    @Override
    public void close() throws IOException {
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.CHANNEL_CLOSE);
        sendMessage(webSocketMessageV1);

        if (state.compareAndSet(NORMAL, CLOSING)) {
            try {
                fireCloseEvent();
            } finally {
                state.set(CLOSED);
            }
        }
    }

    public void closePassively() throws IOException {
        // 被动关闭，暂时不发送响应，没啥用
        // WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        // webSocketMessageV1.setType(WebSocketMessageType.resp);
        // webSocketMessageV1.setPayloadType(defaultPayloadType);
        // WebSocketMessageUtil.setPayload(webSocketMessageV1, defaultPayloadType, WebSocketResponse.success());
        // sendMessage(webSocketMessageV1);

        if (state.compareAndSet(NORMAL, CLOSING)) {
            try {
                fireCloseEvent();
            } finally {
                state.set(CLOSED);
            }
        }
    }

    private void sendMessage(WebSocketMessageV1 webSocketMessageV1) throws IOException {

        if (isClosed()) {
            throw new IOException("WebSocketChannel has been closed");
        }

        WebSocketMessageUtil.fillWebSocketMessage(webSocketMessageV1, channelId, service, endpoint, defaultPayloadType);
        session.send(webSocketMessageV1);
    }

    private void fireCloseEvent() {
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        sessionEventHandler.fireEventAndRemove(Event.CLOSE, CloseStatus.NORMAL, this);
        AnnotationWebSocketHandler.removeWebSocketChannel(session, getEndpoint(), this);
    }
}
