
package io.github.hyfsy.frame.websocket.reactor;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.web.reactive.socket.CloseStatus;

import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketChannel;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;
import io.github.hyfsy.frame.websocket.reactor.event.Event;
import io.github.hyfsy.frame.websocket.reactor.event.SessionEventHandler;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

import reactor.core.publisher.Mono;

public class DefaultWebSocketChannel implements WebSocketChannel {

    private final Map<String, Object> attributes = new ConcurrentHashMap<>();
    private final ServiceWebSocketSession session;
    private final String service;
    private final String endpoint;
    private final PayloadType defaultPayloadType;
    private final String channelId;

    private final AtomicBoolean closed = new AtomicBoolean(false);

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
    public boolean isClosed() {
        return closed.get();
    }

    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }

    @Override
    public Mono<Void> writeBinary(byte[] bytes) {
        return writeBinary(bytes, null);
    }

    @Override
    public Mono<Void> writeText(String text) {
        return writeText(text, null);
    }

    @Override
    public Mono<Void> writeBinary(byte[] bytes, Map<String, String> headers) {
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.RESP);
        webSocketMessageV1.setHeaders(headers);
        webSocketMessageV1.setPayloadType(PayloadType.BINARY);
        webSocketMessageV1.setPayload(bytes);
        return sendMessage(webSocketMessageV1);
    }

    @Override
    public Mono<Void> writeText(String text, Map<String, String> headers) {
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.RESP); // TODO ?
        webSocketMessageV1.setHeaders(headers);
        webSocketMessageV1.setPayloadType(PayloadType.TEXT);
        webSocketMessageV1.setPayload(text);
        return sendMessage(webSocketMessageV1);
    }

    @Override
    public Mono<Void> close() {
        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        webSocketMessageV1.setType(WebSocketMessageType.CHANNEL_CLOSE);
        return sendMessage(webSocketMessageV1).doOnSuccess(r -> {
            if (closed.compareAndSet(false, true)) {
                fireCloseEvent();
            }
        });
    }

    public Mono<Void> closePassively() {
        // 被动关闭，暂时不发送响应，没啥用
        // WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        // webSocketMessageV1.setType(WebSocketMessageType.resp);
        // webSocketMessageV1.setPayloadType(defaultPayloadType);
        // WebSocketMessageUtil.setPayload(webSocketMessageV1, defaultPayloadType, WebSocketResponse.success());
        //
        // return sendMessage(webSocketMessageV1).doOnSuccess(r -> {
        // if (closed.compareAndSet(false, true)) {
        // fireCloseEvent();
        // }
        // });

        if (closed.compareAndSet(false, true)) {
            fireCloseEvent();
        }
        return Mono.empty();
    }

    private Mono<Void> sendMessage(WebSocketMessageV1 webSocketMessageV1) {
        if (isClosed()) {
            return Mono.error(() -> new IllegalStateException("WebSocketChannel has been closed"));
        }
        WebSocketMessageUtil.fillWebSocketMessage(webSocketMessageV1, channelId, service, endpoint, defaultPayloadType);
        return session.send(webSocketMessageV1);
    }

    private void fireCloseEvent() {
        SessionEventHandler sessionEventHandler = SessionEventHandler.get(session);
        sessionEventHandler.fireEventAndRemove(Event.CLOSE, CloseStatus.NORMAL, this);
        AnnotationWebSocketHandler.removeWebSocketChannel(session, getEndpoint(), this);
    }
}
