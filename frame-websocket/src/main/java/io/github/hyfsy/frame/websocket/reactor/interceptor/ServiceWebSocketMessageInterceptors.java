
package io.github.hyfsy.frame.websocket.reactor.interceptor;

import java.util.List;

import org.springframework.util.CollectionUtils;

import io.github.hyfsy.frame.websocket.api.Stage;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.interceptor.WebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

public class ServiceWebSocketMessageInterceptors {

    private final List<ServiceWebSocketMessageInterceptor> serviceWebSocketMessageInterceptors;
    private final WebSocketMessageInterceptors webSocketMessageInterceptors;

    public ServiceWebSocketMessageInterceptors(List<ServiceWebSocketMessageInterceptor> serviceWebSocketMessageInterceptors,
        WebSocketMessageInterceptors webSocketMessageInterceptors) {
        this.serviceWebSocketMessageInterceptors = serviceWebSocketMessageInterceptors;
        this.webSocketMessageInterceptors = webSocketMessageInterceptors;
    }

    public WebSocketMessageV1 interceptMessage(ServiceWebSocketSession session, WebSocketMessageV1 message,
        Stage stage) {
        if (!CollectionUtils.isEmpty(serviceWebSocketMessageInterceptors)) {
            for (ServiceWebSocketMessageInterceptor messageInterceptor : serviceWebSocketMessageInterceptors) {
                message = messageInterceptor.intercept(session, message, stage);
            }
            webSocketMessageInterceptors.interceptMessage(message, stage);
        }
        return message;
    }

    // public WebSocketMessageV1 interceptMessage(ClientWebSocketSession session, WebSocketMessageV1 message,
    // Stage stage) {
    // if (!CollectionUtils.isEmpty(clientMessageInterceptors)) {
    // for (ServiceWebSocketMessageInterceptor messageInterceptor : clientMessageInterceptors) {
    // message = messageInterceptor.intercept(session, message, stage);
    // }
    // webSocketMessageInterceptors.interceptMessage(message, stage);
    // }
    // return message;
    // }
    //
    // public WebSocketMessageV1 interceptMessage(ServerWebSocketSession session, WebSocketMessageV1 message,
    // Stage stage) {
    // if (!CollectionUtils.isEmpty(clientMessageInterceptors)) {
    // for (ServiceWebSocketMessageInterceptor messageInterceptor : clientMessageInterceptors) {
    // message = messageInterceptor.intercept(session, message, stage);
    // }
    // webSocketMessageInterceptors.interceptMessage(message, stage);
    // }
    // return message;
    // }
}
