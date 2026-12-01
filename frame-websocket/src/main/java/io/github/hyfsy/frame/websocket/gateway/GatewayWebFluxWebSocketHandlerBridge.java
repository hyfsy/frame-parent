
package io.github.hyfsy.frame.websocket.gateway;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebRequest;
import io.github.hyfsy.frame.websocket.config.WebSocketProperties;
import io.github.hyfsy.frame.websocket.reactor.AnnotationWebSocketHandler;

import reactor.core.publisher.Mono;

/**
 * 发给网关自身的情况，直接转发到本地执行，不重新建立链接
 */
public class GatewayWebFluxWebSocketHandlerBridge {

    // sessionId -> connected
    private final Map<String, Boolean> connectedMap = new ConcurrentHashMap<>();
    private final Object connectLock = new Object();

    @Autowired(required = false)
    private SimpleUrlHandlerMapping webfluxWebSocketHandlerMapping;
    @Autowired
    private WebSocketProperties webSocketProperties;

    @SpringApplicationName
    private String appName;

    private AnnotationWebSocketHandler annotationWebSocketHandler;

    private static final String KEY = "TO_SELF";

    public boolean hasBridge(ServiceWebSocketSession session) {
        return session.getAttributes().containsKey(KEY);
    }

    public boolean needBridge(WebSocketWebRequest request) {
        String service = request.getMessage().getService();
        boolean isToSelf = appName.equals(service);
        if (isToSelf && !request.getSession().getAttributes().containsKey(KEY)) {
            request.getSession().getAttributes().put(KEY, true);
        }
        return isToSelf;
    }

    public Mono<Void> handle(WebSocketWebRequest request) {
        ServiceWebSocketSession session = request.getSession();
        initAnnotationWebSocketHandler();
        Boolean connectNotified = connectedMap.get(session.getId());
        if (connectNotified == null) {
            synchronized (connectLock) {
                connectNotified = connectedMap.get(session.getId());
                if (connectNotified == null) {
                    annotationWebSocketHandler.doOnConnected(session); // 不一样的地方在于发送第一条消息才执行connect
                    connectedMap.put(session.getId(), Boolean.TRUE);
                }
            }
        }
        // 直接调用，跳过内部的过滤器逻辑
        return annotationWebSocketHandler.doHandle(request);
    }

    public void onError(ServiceWebSocketSession session, Throwable t) {
        initAnnotationWebSocketHandler();
        annotationWebSocketHandler.doOnError(session, t);
    }

    public void onComplete(ServiceWebSocketSession session) {
        initAnnotationWebSocketHandler();
        connectedMap.remove(session.getId());
        annotationWebSocketHandler.doOnComplete(session);
    }

    private void initAnnotationWebSocketHandler() {

        if (annotationWebSocketHandler != null) {
            return;
        }

        if (webfluxWebSocketHandlerMapping == null) {
            throw new UnsupportedOperationException("webfluxWebSocketHandlerMapping is null");
        }

        WebSocketHandler webSocketHandler =
            (WebSocketHandler)webfluxWebSocketHandlerMapping.getUrlMap().get(webSocketProperties.getApiPath());

        if (webSocketHandler == null) {
            throw new UnsupportedOperationException("webSocketHandler is null");
        }
        if (!(webSocketHandler instanceof AnnotationWebSocketHandler)) {
            throw new UnsupportedOperationException("webSocketHandler not a AnnotationWebSocketHandler instance");
        }
        this.annotationWebSocketHandler = (AnnotationWebSocketHandler)webSocketHandler;
    }
}
