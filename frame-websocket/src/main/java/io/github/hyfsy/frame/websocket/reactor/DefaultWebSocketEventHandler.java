
package io.github.hyfsy.frame.websocket.reactor;

import io.github.hyfsy.frame.websocket.Loggers;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketEventHandler;

public class DefaultWebSocketEventHandler implements WebSocketEventHandler {

    private final String endpoint;

    public DefaultWebSocketEventHandler(String endpoint) {
        this.endpoint = endpoint;
    }

    @Override
    public void onOpen(OnOpenEvent event) {
        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("WebSocket session opened on endpoint: {}", endpoint);
        }
    }

    @Override
    public void onError(OnErrorEvent event) {
        Loggers.WEBSOCKET.error("WebSocket session process error on endpoint: {}", endpoint, event.getThrowable());
    }

    @Override
    public void onClose(OnCloseEvent event) {
        if (Loggers.WEBSOCKET.isDebugEnabled()) {
            Loggers.WEBSOCKET.debug("WebSocket session closed on endpoint: {}, status: {}", endpoint,
                event.getCloseStatus());
        }
    }
}
