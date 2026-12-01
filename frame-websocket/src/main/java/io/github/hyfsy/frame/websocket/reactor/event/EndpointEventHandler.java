
package io.github.hyfsy.frame.websocket.reactor.event;

import java.util.concurrent.atomic.AtomicBoolean;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketChannel;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketEventHandler;

public class EndpointEventHandler {

    private final WebSocketChannel channel;
    private final WebSocketEventHandler eventHandler;
    private final AtomicBoolean opened = new AtomicBoolean(false);
    private final AtomicBoolean errored = new AtomicBoolean(false);
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public EndpointEventHandler(WebSocketChannel channel, WebSocketEventHandler eventHandler) {
        this.channel = channel;
        this.eventHandler = eventHandler;
    }

    public void onOpen(WebSocketEventHandler.OnOpenEvent event) {
        if (opened.compareAndSet(false, true)) {
            try {
                eventHandler.onOpen(event);
            } catch (Exception e) {
                Loggers.WEBSOCKET.error("Handle open event error, handler: {}", this.getClass().getName(), e);
            }
        }
    }

    public void onError(WebSocketEventHandler.OnErrorEvent event) {
        // if (errored.compareAndSet(false, true)) {
            try {
                eventHandler.onError(event);
            } catch (Exception e) {
                Loggers.WEBSOCKET.error("Handle error event error, handler: {}", this.getClass().getName(), e);
            }
        // }
    }

    public void onClose(WebSocketEventHandler.OnCloseEvent event) {
        if (closed.compareAndSet(false, true)) {
            try {
                eventHandler.onClose(event);
            } catch (Exception e) {
                Loggers.WEBSOCKET.error("Handle close event error, handler: {}", this.getClass().getName(), e);
            }
        }
    }
}
