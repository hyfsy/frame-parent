
package io.github.hyfsy.frame.websocket.reactor;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.MethodParameter;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ValueConstants;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.reactive.socket.WebSocketSession;

import io.github.hyfsy.frame.websocket.api.HttpStatusWebSocketException;
import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketPacket;
import io.github.hyfsy.frame.websocket.api.annotation.WebSocketBody;
import io.github.hyfsy.frame.websocket.api.annotation.WebSocketHeader;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketChannel;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession;

import reactor.core.publisher.Mono;

public class ArgumentResolver {

    public static final DefaultParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    public static Mono<Object[]> resolve(ServiceWebSocketSession session, WebSocketChannel webSocketChannel,
                                         WebSocketPacket packet, HandlerMethod handlerMethod) {

        MethodParameter[] methodParameters = handlerMethod.getMethodParameters();
        Object[] args = new Object[methodParameters.length];
        for (int i = 0; i < methodParameters.length; i++) {
            MethodParameter methodParameter = methodParameters[i];
            Class<?> parameterType = methodParameter.getParameterType();
            if (parameterType == WebSocketChannel.class) {
                args[i] = webSocketChannel;
                continue;
            }
            if (parameterType == WebSocketPacket.class) {
                args[i] = packet;
                continue;
            }
            if (parameterType == ServiceWebSocketSession.class) {
                args[i] = session;
                continue;
            }
            if (parameterType == WebSocketSession.class) {
                args[i] = session.getRawSession();
                continue;
            }
            if (methodParameter.hasParameterAnnotation(WebSocketBody.class)) {
                WebSocketBody annotation = methodParameter.getParameterAnnotation(WebSocketBody.class);
                if (packet.getPayloadType() == PayloadType.TEXT) {
                    String text = (String)packet.getPayload();
                    if (text == null && annotation.required()) {
                        throw new HttpStatusWebSocketException(HttpStatus.BAD_REQUEST,
                            "WebSocketBody is empty, endpoint: " + packet.getEndpoint());
                    }
                    args[i] = WebSocketMessageUtil.decodePayloadToObject(text, methodParameter.getGenericParameterType());
                    // if (text != null) {
                    //     boolean simpleProperty = BeanUtils.isSimpleProperty(methodParameter.getParameterType());
                    //     if (simpleProperty) {
                    //         String name = annotation.name();
                    //         if (name == null || name.isEmpty()) {
                    //             methodParameter.initParameterNameDiscovery(parameterNameDiscoverer);
                    //             name = methodParameter.getParameterName();
                    //         }
                    //         JSONObject jsonObject = JSON.parseObject(text);
                    //         args[i] = jsonObject.getObject(name, methodParameter.getParameterType());
                    //     } else {
                    //         args[i] = JSON.parseObject(text, methodParameter.getGenericParameterType());
                    //     }
                    // }
                } else if (packet.getPayloadType() == PayloadType.BINARY) {
                    byte[] binary = (byte[])packet.getPayload();
                    if (binary == null && annotation.required()) {
                        throw new HttpStatusWebSocketException(HttpStatus.BAD_REQUEST,
                            "WebSocketBody is empty, endpoint: " + packet.getEndpoint());
                    }
                    args[i] = WebSocketMessageUtil.decodePayloadToObject(binary, methodParameter.getGenericParameterType());
                    // if (binary != null) {
                    //     String text = new String(binary);
                    //     boolean simpleProperty = BeanUtils.isSimpleProperty(methodParameter.getParameterType());
                    //     if (simpleProperty) {
                    //         String name = annotation.name();
                    //         if (name == null || name.isEmpty()) {
                    //             methodParameter.initParameterNameDiscovery(parameterNameDiscoverer);
                    //             name = methodParameter.getParameterName();
                    //         }
                    //         JSONObject jsonObject = JSON.parseObject(text);
                    //         args[i] = jsonObject.getObject(name, methodParameter.getParameterType());
                    //     } else {
                    //         args[i] = JSON.parseObject(text, methodParameter.getGenericParameterType());
                    //     }
                    // }
                }
                continue;
            }
            if (methodParameter.hasParameterAnnotation(WebSocketHeader.class)) {
                WebSocketHeader annotation = methodParameter.getParameterAnnotation(WebSocketHeader.class);
                Map<String, String> headers = packet.getHeaders();
                if (headers != null) {
                    String name = annotation.name();
                    if (name == null || name.isEmpty()) {
                        methodParameter.initParameterNameDiscovery(parameterNameDiscoverer);
                        name = methodParameter.getParameterName();
                    }
                    String headerValue = headers.get(name);
                    if (headerValue == null) {
                        if (annotation.required()) {
                            throw new HttpStatusWebSocketException(HttpStatus.BAD_REQUEST, "WebSocketHeader ["
                                + annotation.name() + "] not found, endpoint: " + packet.getEndpoint());
                        }
                        if (!annotation.defaultValue().equals(ValueConstants.DEFAULT_NONE)) {
                            headerValue = annotation.defaultValue();
                        }
                    }
                    args[i] = headerValue;
                }
                continue;
            }
            if (parameterType == byte[].class) {
                if (packet.getPayloadType() == PayloadType.TEXT) {
                    args[i] = ((String)packet.getPayload()).getBytes(StandardCharsets.UTF_8);
                } else if (packet.getPayloadType() == PayloadType.BINARY) {
                    args[i] = (byte[])packet.getPayload();
                }
                continue;
            }
            if (parameterType == String.class) {
                if (packet.getPayloadType() == PayloadType.TEXT) {
                    args[i] = (String)packet.getPayload();
                } else if (packet.getPayloadType() == PayloadType.BINARY) {
                    args[i] = new String((byte[])packet.getPayload());
                }
                continue;
            }
        }

        return Mono.just(args);
    }
}
