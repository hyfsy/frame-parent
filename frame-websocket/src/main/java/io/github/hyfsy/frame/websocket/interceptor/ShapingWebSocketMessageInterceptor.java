
package io.github.hyfsy.frame.websocket.interceptor;

import java.util.UUID;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.websocket.api.*;

@Order(Ordered.LOWEST_PRECEDENCE)
public class ShapingWebSocketMessageInterceptor implements WebSocketMessageInterceptor {
    @Override
    public WebSocketMessageV1 intercept(WebSocketMessageV1 message, Stage stage) {

        if (!StringUtils.hasText(message.getMessageId())) {
            message.setMessageId(UUID.randomUUID().toString());
        }
        if (message.getType() == null) {
            throw new IllegalArgumentException("message type is null");
        }
        if (!StringUtils.hasText(message.getService())) {
            throw new IllegalArgumentException("service is null");
        }
        if (!StringUtils.hasText(message.getEndpoint())) {
            if (message.getType() == WebSocketMessageType.CLOSE) {
                // ignored
            } else {
                throw new IllegalArgumentException("endpoint is null");
            }
        }
        if (message.getPayloadType() == null) {
            Object payload = message.getPayload();
            if (payload == null) {
                throw new IllegalArgumentException("payload type is null");
            } else {
                if (payload instanceof String) {
                    message.setPayloadType(PayloadType.TEXT);
                } else if (payload instanceof byte[]) {
                    message.setPayloadType(PayloadType.BINARY);
                } else {
                    throw new IllegalStateException("payload not a string or byte[]");
                }
            }
        }
        return message;
    }
}
