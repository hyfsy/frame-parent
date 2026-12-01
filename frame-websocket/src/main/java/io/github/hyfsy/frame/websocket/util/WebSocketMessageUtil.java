
package io.github.hyfsy.frame.websocket.util;

import java.lang.reflect.Type;
import java.util.Iterator;
import java.util.ServiceLoader;

import io.github.hyfsy.frame.websocket.api.*;
import io.github.hyfsy.frame.websocket.codec.DefaultCodec;
import io.github.hyfsy.frame.websocket.codec.FastJsonCodec;
import io.github.hyfsy.frame.websocket.codec.JacksonCodec;

public class WebSocketMessageUtil {

    private static final Codec CODEC = getCodec();

    private static Codec getCodec() {
        ServiceLoader<Codec> loader = ServiceLoader.load(Codec.class, WebSocketMessageUtil.class.getClassLoader());
        Iterator<Codec> iterator = loader.iterator();
        if (!iterator.hasNext()) {
            try {
                Class.forName("com.fasterxml.jackson.databind.ObjectMapper");
                return new JacksonCodec();
            } catch (Throwable t) {
            }
            try {
                Class.forName("com.alibaba.fastjson.JSON");
                return new FastJsonCodec();
            } catch (Throwable t) {
                return new DefaultCodec();
            }
        }
        return iterator.next();
    }

    public static byte[] encodePayloadToBinary(Object payload) {
        return CODEC.encodeToBinary(payload);
    }

    public static String encodePayloadToText(Object payload) {
        return CODEC.encodeToText(payload);
    }

    public static <T> WebSocketResponse<T> decodeResponsePayloadToObject(Object payload, Class<T> klass) {
        if (payload == null || klass == null) {
            return null;
        }
        Type type = new ParameterizedTypeImpl(WebSocketResponse.class, new Type[] {klass});
        WebSocketResponse<T> response = decodePayloadToObject(payload, type);
        return response;
    }

    // public static <T> T decodePayloadToObject(Object payload, Class<T> klass) {
    // return decodePayloadToObject(payload, (Type)klass);
    // }

    public static <T> T decodePayloadToObject(Object payload, Type type) {
        if (payload == null || type == null) {
            return null;
        }
        if (payload instanceof byte[]) {
            return CODEC.decodeBinary((byte[])payload, type);
        } else if (payload instanceof String) {
            return CODEC.decodeText((String)payload, type);
        } else {
            throw new UnsupportedOperationException(payload.getClass().getName());
        }
    }

    public static void setPayload(WebSocketMessageV1 message, PayloadType payloadType, Object payload) {
        if (message == null || payloadType == null || payload == null) {
            return;
        }
        if (payload instanceof String) {
            if (payloadType != PayloadType.TEXT) {
                throw new UnsupportedOperationException("text convert to binary");
            }
            message.setPayload(payload);
            message.setPayloadType(PayloadType.TEXT);
        } else if (payload instanceof byte[]) {
            if (payloadType != PayloadType.BINARY) {
                throw new UnsupportedOperationException("binary convert to text");
            }
            message.setPayload(payload);
            message.setPayloadType(PayloadType.BINARY);
        } else {
            if (payloadType == PayloadType.BINARY) {
                message.setPayload(encodePayloadToBinary(payload));
            } else if (payloadType == PayloadType.TEXT) {
                message.setPayload(encodePayloadToText(payload));
            }
        }
    }

    public static void fillWebSocketMessage(WebSocketMessageV1 message, String messageId, String service,
        String endpoint, PayloadType defaultPayloadType) {
        if (message == null) {
            return;
        }
        if (isBlank(message.getMessageId())) {
            message.setMessageId(messageId);
        }
        if (isBlank(message.getService())) {
            message.setService(service);
        }
        if (isBlank(message.getEndpoint())) {
            message.setEndpoint(endpoint);
        }
        if (message.getPayloadType() == null) {
            Object payload = message.getPayload();
            if (payload == null) {
                message.setPayloadType(defaultPayloadType);
            } else {
                if (payload instanceof String) {
                    message.setPayloadType(PayloadType.TEXT);
                } else if (payload instanceof byte[]) {
                    message.setPayloadType(PayloadType.BINARY);
                }
            }
        }
        if (message.getType() == null) {
            message.setType(WebSocketMessageType.RESP);
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

}
