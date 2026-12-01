
package io.github.hyfsy.frame.websocket.api;

import java.util.Collections;
import java.util.Map;

public class WebSocketPacket {

    private final String messageId;
    private final WebSocketMessageType type;
    private final String service;
    private final String endpoint;

    private final Map<String, String> headers;

    private final PayloadType payloadType;
    // required: byte[] or String
    private final Object payload;

    public WebSocketPacket(String messageId, WebSocketMessageType type, String service, String endpoint,
        Map<String, String> headers, PayloadType payloadType, Object payload) {
        this.messageId = messageId;
        this.type = type;
        this.service = service;
        this.endpoint = endpoint;
        this.headers = headers == null ? Collections.emptyMap() : Collections.unmodifiableMap(headers);
        this.payloadType = payloadType;
        this.payload = payload;
    }

    public String getMessageId() {
        return messageId;
    }

    public WebSocketMessageType getType() {
        return type;
    }

    public String getService() {
        return service;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public PayloadType getPayloadType() {
        return payloadType;
    }

    public Object getPayload() {
        return payload;
    }

    public byte[] getBinary() {
        Object data = payload;
        if (data == null) {
            return null;
        }
        if (!(data instanceof byte[])) {
            throw new IllegalStateException("Not a binary message");
        }
        return (byte[])data;
    }

    public String getText() {
        Object data = payload;
        if (data == null) {
            return null;
        }
        if (!(data instanceof String)) {
            throw new IllegalStateException("Not a text message");
        }
        return (String)data;
    }

    @Override
    public String toString() {
        return String.format(
            "WebSocketPacket{messageId[%s], type[%s], service[%s], endpoint[%s], headers[%s], payloadType[%s], payload[%s]",
            messageId, type, service, endpoint, headers, payloadType, payload);
    }
}
