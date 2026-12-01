
package io.github.hyfsy.frame.websocket.codec;

import java.lang.reflect.Type;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import io.github.hyfsy.frame.websocket.api.*;
import io.github.hyfsy.frame.websocket.util.ParameterizedTypeImpl;
import io.github.hyfsy.frame.websocket.util.WebSocketMessageUtil;

import lombok.Data;

public class WebSocketMessageV1Codec {

    private static final WebSocketMessageV1Codec codec = new WebSocketMessageV1Codec();

    private WebSocketMessageV1Codec() {}

    public static WebSocketMessageV1Codec getInstance() {
        return codec;
    }

    public WebSocketMessageV1 decodeText(String payload) {

        // GatewayWsMessage_Template_Decode_For_FastJson template =
        // WebSocketMessageUtil.decodePayloadToObject(payload, GatewayWsMessage_Template_Decode_For_FastJson.class);

        GatewayWsMessage_Template_Encode_For_FastJson template =
                WebSocketMessageUtil.decodePayloadToObject(payload, GatewayWsMessage_Template_Encode_For_FastJson.class);

        WebSocketMessageV1 webSocketMessageV1 = new WebSocketMessageV1();
        checkVersion(template.getVersion());
        webSocketMessageV1.setMessageId(template.getMessageId());
        webSocketMessageV1.setType(template.getType());
        webSocketMessageV1.setService(template.getService());
        webSocketMessageV1.setEndpoint(template.getEndpoint());
        webSocketMessageV1.setHeaders(template.getHeaders());
        webSocketMessageV1.setPayloadType(PayloadType.TEXT);
        String textPayload = WebSocketMessageUtil.encodePayloadToText(template.getPayload());
        webSocketMessageV1.setPayload(textPayload);
        // webSocketMessageV1.setPayload(template.getPayload());
        return webSocketMessageV1;
    }

    public WebSocketMessageV1 decodeBinary(ByteBuffer payload) {
        int version = payload.getInt();
        checkVersion(version);
        int messageIdLength = payload.getInt();
        int typeLength = payload.getInt();
        int serviceLength = payload.getInt();
        int endpointLength = payload.getInt();
        int headersLength = payload.getInt();
        int payloadTypeLength = payload.getInt();
        int dataLength = payload.getInt();
        byte[] bytes = null;

        bytes = new byte[messageIdLength];
        payload.get(bytes);
        String messageId = new String(bytes);

        bytes = new byte[typeLength];
        payload.get(bytes);
        String typeString = new String(bytes);
        WebSocketMessageType type = WebSocketMessageType.valueOf(typeString);

        bytes = new byte[serviceLength];
        payload.get(bytes);
        String service = new String(bytes);

        bytes = new byte[endpointLength];
        payload.get(bytes);
        String endpoint = new String(bytes);

        bytes = new byte[headersLength];
        payload.get(bytes);
        String headersString = new String(bytes);
        Map<String, String> headers = WebSocketMessageUtil.decodePayloadToObject(headersString, new ParameterizedTypeImpl(Map.class, new Type[] {String.class, String.class}));
        // Map<String, String> headers = JSON.parseObject(headersString, new TypeReference<Map<String, String>>() {});

        bytes = new byte[payloadTypeLength];
        payload.get(bytes);
        String payloadTypeString = new String(bytes);
        PayloadType payloadType = PayloadType.valueOf(payloadTypeString);

        bytes = new byte[dataLength];
        payload.get(bytes);
        byte[] data = bytes;

        WebSocketMessageV1 message = new WebSocketMessageV1();
        message.setMessageId(messageId);
        message.setType(type);
        message.setService(service);
        message.setEndpoint(endpoint);
        message.setHeaders(headers);
        message.setPayloadType(payloadType);
        message.setPayload(data);
        return message;
    }

    public String encodeText(WebSocketMessageV1 message) {
        GatewayWsMessage_Template_Encode_For_FastJson template = new GatewayWsMessage_Template_Encode_For_FastJson();
        template.setVersion(WebSocketConstants.DEFAULT_VERSION);
        template.setMessageId(message.getMessageId());
        template.setType(message.getType());
        template.setService(message.getService());
        template.setEndpoint(message.getEndpoint());
        template.setHeaders(message.getHeaders());
        template.setPayloadType(message.getPayloadType());
        String payload = (String) message.getPayload();
        // if (payload.startsWith("{") || payload.startsWith("[")) {
        //     template.setPayload(JSON.parseObject((String) message.getPayload()));
        // }
        // else {
            template.setPayload(message.getPayload());
        // }
        return WebSocketMessageUtil.encodePayloadToText(template);
    }

    public ByteBuffer encodeBinary(WebSocketMessageV1 message) {
        int version = WebSocketConstants.DEFAULT_VERSION;
        String messageId = message.getMessageId();
        int messageIdLength = messageId.length();
        String typeString = message.getType().name();
        int typeLength = typeString.length();
        String service = message.getService();
        int serviceLength = service.length();
        String endpoint = message.getEndpoint();
        int endpointLength = endpoint.length();
        String headersString = WebSocketMessageUtil.encodePayloadToText(message.getHeaders());
        int headersLength = headersString.length();
        String payloadTypeString = message.getType().name();
        int payloadTypeLength = payloadTypeString.length();
        byte[] data = (byte[])message.getPayload();
        int dataLength = data.length;
        int byteBufferCapacity = 4 + 7 * 4 + messageIdLength + typeLength + serviceLength + endpointLength + headersLength
            + payloadTypeLength + dataLength;
        ByteBuffer buffer = ByteBuffer.allocate(byteBufferCapacity);
        buffer.putInt(version);
        buffer.putInt(messageIdLength);
        buffer.put(messageId.getBytes(StandardCharsets.UTF_8));
        buffer.putInt(typeLength);
        buffer.put(typeString.getBytes(StandardCharsets.UTF_8));
        buffer.putInt(serviceLength);
        buffer.put(service.getBytes(StandardCharsets.UTF_8));
        buffer.putInt(endpointLength);
        buffer.put(endpoint.getBytes(StandardCharsets.UTF_8));
        buffer.putInt(headersLength);
        buffer.put(headersString.getBytes(StandardCharsets.UTF_8));
        buffer.putInt(payloadTypeLength);
        buffer.put(payloadTypeString.getBytes(StandardCharsets.UTF_8));
        buffer.putInt(dataLength);
        buffer.put(data);
        return buffer;
    }

    private void checkVersion(Integer version) {
        if (version == null || version != WebSocketConstants.VERSION_V1) {
            throw new WebSocketMessageCodecException("Message not support, version: " + version);
        }
    }

    @Data
    static class GatewayWsMessage_Template_Decode_For_FastJson {
        private Integer version; // 添加版本支持
        private String messageId;
        private String service;
        private String endpoint;
        private Map<String, String> headers;
        private String payload; // 这个Object类型json解析不兼容，此处修改下
        private PayloadType payloadType = PayloadType.TEXT;
        private WebSocketMessageType type = WebSocketMessageType.REQ;
    }

    @Data
    static class GatewayWsMessage_Template_Encode_For_FastJson {
        private Integer version; // 添加版本支持
        private String messageId;
        private String service;
        private String endpoint;
        private Map<String, String> headers;
        private Object payload; // 这个Object类型json解析不兼容，此处修改下
        private WebSocketMessageType type = WebSocketMessageType.REQ;
        private PayloadType payloadType = PayloadType.TEXT;
    }
}
