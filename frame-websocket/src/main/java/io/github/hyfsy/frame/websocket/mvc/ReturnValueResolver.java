
package io.github.hyfsy.frame.websocket.mvc;

import java.util.HashMap;

import io.github.hyfsy.frame.websocket.api.mvc.WebSocketChannel;
import org.springframework.web.method.HandlerMethod;

import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketHeadersAware;
import io.github.hyfsy.frame.websocket.api.WebSocketPacket;

public class ReturnValueResolver {

    public static WebSocketMessageV1 resolve(WebSocketChannel webSocketChannel, WebSocketPacket packet, Object result,
                                             HandlerMethod handlerMethod) {
        if (result == null) {
            return null;
        }
        if (result instanceof byte[]) {
            WebSocketMessageV1 message = new WebSocketMessageV1();
            message.setMessageId(packet.getMessageId());
            message.setService(packet.getService());
            message.setEndpoint(packet.getEndpoint());
            message.setPayload(result);
            message.setPayloadType(PayloadType.BINARY);
            return message;
        } else if (result instanceof String) {
            WebSocketMessageV1 message = new WebSocketMessageV1();
            message.setMessageId(packet.getMessageId());
            message.setService(packet.getService());
            message.setEndpoint(packet.getEndpoint());
            message.setPayload(result);
            message.setPayloadType(PayloadType.TEXT);
            return message;
        } else {
            WebSocketMessageV1 message = new WebSocketMessageV1();
            if (result instanceof WebSocketHeadersAware) {
                WebSocketHeadersAware webSocketHeadersAware = (WebSocketHeadersAware)result;
                HashMap<String, String> headers = new HashMap<>(webSocketHeadersAware.headers());
                message.setHeaders(headers);
            }
            WebSocketMessageUtil.setPayload(message, packet.getPayloadType(), result);
            return message;
        }
    }
}
