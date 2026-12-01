
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.socket.WebFluxWebSocketGraceShutdown;
import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

public class LosslessNoticeWebFluxSocketInterceptor extends AbstractWebSocketLosslessNoticeService
    implements ServiceWebSocketMessageInterceptor {

    @Override
    public WebSocketMessageV1 intercept(ServiceWebSocketSession session, WebSocketMessageV1 message, Stage stage) {
        if (session == null) {
            return message;
        }
        return intercept(session.getId(), session, session.getAttributes(), message, stage);
    }

    @Override
    protected void processChannelReconnect(Object sessionObject, WebSocketMessageV1 message) {
        WebFluxWebSocketGraceShutdown.handleShutdown((ServiceWebSocketSession)sessionObject, message);
    }
}
