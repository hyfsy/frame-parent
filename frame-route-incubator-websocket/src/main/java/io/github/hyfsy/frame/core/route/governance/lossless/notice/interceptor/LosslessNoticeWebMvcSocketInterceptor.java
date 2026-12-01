
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.socket.WebMvcWebSocketGraceShutdown;
import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketSession;

public class LosslessNoticeWebMvcSocketInterceptor extends AbstractWebSocketLosslessNoticeService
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
        WebMvcWebSocketGraceShutdown.handleShutdown((ServiceWebSocketSession)sessionObject, message);
    }
}
