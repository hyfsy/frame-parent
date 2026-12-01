
package io.github.hyfsy.frame.websocket.reactor.event;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

import org.springframework.web.reactive.socket.CloseStatus;

import io.github.hyfsy.frame.websocket.api.reactor.WebSocketChannel;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketEventHandler;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

public class SessionEventHandler {

    private final ServiceWebSocketSession session;
    private final Map<WebSocketChannel, EndpointEventHandler> eventHolders = new ConcurrentHashMap<>();

    private final Object LOCK = new Object();

    public SessionEventHandler(ServiceWebSocketSession session) {
        this.session = session;
    }

    private static final String KEY = "SESSION_EVENT_HANDLER";

    public static SessionEventHandler get(ServiceWebSocketSession session) {
        SessionEventHandler sessionEventHandler = (SessionEventHandler)session.getAttributes().get(KEY);
        if (sessionEventHandler == null) {
            synchronized (session) {
                sessionEventHandler = (SessionEventHandler)session.getAttributes().get(KEY);
                if (sessionEventHandler == null) {
                    sessionEventHandler = new SessionEventHandler(session);
                    session.getAttributes().put(KEY, sessionEventHandler);
                }
            }
        }
        return sessionEventHandler;
    }

    public void registerAndFire(WebSocketChannel channel,
        Supplier<WebSocketEventHandler> webSocketEventHandlerSupplier) {
        register(channel, webSocketEventHandlerSupplier);
        fireEvent(Event.OPEN, null, channel);
    }

    public void register(WebSocketChannel channel, Supplier<WebSocketEventHandler> webSocketEventHandlerSupplier) {
        if (registered(channel)) {
            return;
        }
        WebSocketEventHandler webSocketEventHandler = webSocketEventHandlerSupplier.get();
        if (webSocketEventHandler == null) {
            // 会通知到每个断点，暂不设置默认
            // webSocketEventHandler = new DefaultWebSocketEventHandler(endpoint);
            return;
        }
        synchronized (LOCK) {
            if (registered(channel)) {
                return;
            }
            eventHolders.putIfAbsent(channel, new EndpointEventHandler(channel, webSocketEventHandler));
        }
    }

    public boolean registered(WebSocketChannel channel) {
        return eventHolders.containsKey(channel);
    }

    public void deregister(WebSocketChannel channel) {
        synchronized (LOCK) {
            eventHolders.remove(channel);
        }
    }

    private void clear() {
        synchronized (LOCK) {
            eventHolders.clear();
        }
    }

    public void fireEvent(Event event, Object eventObject) {
        if (eventHolders.isEmpty()) {
            return;
        }
        for (Map.Entry<WebSocketChannel, EndpointEventHandler> entry : eventHolders.entrySet()) {
            initEventAndFire(event, eventObject, entry.getValue());
        }
    }

    public void fireEvent(Event event, Object eventObject, WebSocketChannel channel) {
        if (eventHolders.isEmpty()) {
            return;
        }
        EndpointEventHandler endpointEventHandler = eventHolders.get(channel);
        if (endpointEventHandler == null) {
            return;
        }
        initEventAndFire(event, eventObject, endpointEventHandler);
    }

    public void fireEventAndClear(Event event, Object eventObject) {
        fireEvent(event, eventObject);
        clear();
    }

    public void fireEventAndRemove(Event event, Object eventObject, WebSocketChannel channel) {
        fireEvent(event, eventObject, channel);
        deregister(channel);
    }

    private void initEventAndFire(Event event, Object eventObject, EndpointEventHandler endpointEventHandler) {
        switch (event) {
            case OPEN:
                WebSocketEventHandler.OnOpenEvent openEvent = new WebSocketEventHandler.OnOpenEvent(session);
                endpointEventHandler.onOpen(openEvent);
                break;
            case ERROR:
                WebSocketEventHandler.OnErrorEvent errorEvent =
                    new WebSocketEventHandler.OnErrorEvent(session, (Throwable)eventObject);
                endpointEventHandler.onError(errorEvent);
                break;
            case CLOSE:
                WebSocketEventHandler.OnCloseEvent closeEvent =
                    new WebSocketEventHandler.OnCloseEvent(session, (CloseStatus)eventObject);
                endpointEventHandler.onClose(closeEvent);
                break;
        }
    }
}
