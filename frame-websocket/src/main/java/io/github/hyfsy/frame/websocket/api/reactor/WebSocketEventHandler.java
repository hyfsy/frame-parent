
package io.github.hyfsy.frame.websocket.api.reactor;

import org.springframework.web.reactive.socket.CloseStatus;

public interface WebSocketEventHandler {

    void onOpen(OnOpenEvent event);

    void onError(OnErrorEvent event);

    void onClose(OnCloseEvent event);

    public static class WebSocketEvent {
        private final ServiceWebSocketSession session;

        public WebSocketEvent(ServiceWebSocketSession session) {
            this.session = session;
        }

        public ServiceWebSocketSession getSession() {
            return session;
        }
    }

    public static class OnOpenEvent extends WebSocketEvent {

        public OnOpenEvent(ServiceWebSocketSession session) {
            super(session);
        }
    }

    public static class OnErrorEvent extends WebSocketEvent {
        private final Throwable throwable;

        public OnErrorEvent(ServiceWebSocketSession session, Throwable throwable) {
            super(session);
            this.throwable = throwable;
        }

        public Throwable getThrowable() {
            return throwable;
        }
    }

    public static class OnCloseEvent extends WebSocketEvent {
        private final CloseStatus closeStatus;

        public OnCloseEvent(ServiceWebSocketSession session, CloseStatus closeStatus) {
            super(session);
            this.closeStatus = closeStatus;
        }

        public CloseStatus getCloseStatus() {
            return closeStatus;
        }
    }
}
