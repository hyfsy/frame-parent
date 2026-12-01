
package io.github.hyfsy.frame.websocket.reactor;

import java.util.HashMap;

import io.github.hyfsy.frame.websocket.api.reactor.WebSocketChannel;
import org.springframework.web.method.HandlerMethod;

import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketHeadersAware;
import io.github.hyfsy.frame.websocket.api.WebSocketPacket;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class ReturnValueResolver {

    public static Object resolve(WebSocketChannel webSocketChannel, WebSocketPacket packet, Object result,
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
            return Mono.just(message);
        } else if (result instanceof String) {
            WebSocketMessageV1 message = new WebSocketMessageV1();
            message.setMessageId(packet.getMessageId());
            message.setService(packet.getService());
            message.setEndpoint(packet.getEndpoint());
            message.setPayload(result);
            message.setPayloadType(PayloadType.TEXT);
            return Mono.just(message);
        } else if (result instanceof Mono) {
            Mono<?> mono = (Mono<?>)result;
            return mono.map(r -> {
                return resolve(webSocketChannel, packet, r, handlerMethod);
            });
        } else if (result instanceof Flux) {
            Flux<?> flux = (Flux<?>)result;
            return flux.map(r -> {
                return resolve(webSocketChannel, packet, r, handlerMethod);
            });
        } else {
            WebSocketMessageV1 message = new WebSocketMessageV1();
            if (result instanceof WebSocketHeadersAware) {
                WebSocketHeadersAware webSocketHeadersAware = (WebSocketHeadersAware)result;
                HashMap<String, String> headers = new HashMap<>(webSocketHeadersAware.headers());
                message.setHeaders(headers);
            }
            WebSocketMessageUtil.setPayload(message, packet.getPayloadType(), result);
            return Mono.just(message);
        }
    }

}
