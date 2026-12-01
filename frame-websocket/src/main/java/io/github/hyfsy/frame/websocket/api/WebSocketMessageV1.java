
package io.github.hyfsy.frame.websocket.api;

import java.util.HashMap;
import java.util.Map;

public class WebSocketMessageV1 {

    private String messageId;
    private WebSocketMessageType type = WebSocketMessageType.REQ;
    private String service;
    private String endpoint;

    private Map<String, String> headers;

    private PayloadType payloadType = PayloadType.TEXT;
    // required: byte[] or String
    private Object payload;

    public String getMessageId() {
        return messageId;
    }

    public void setMessageId(String messageId) {
        this.messageId = messageId;
    }

    public WebSocketMessageType getType() {
        return type;
    }

    public void setType(WebSocketMessageType type) {
        this.type = type;
    }

    public String getService() {
        return service;
    }

    public void setService(String service) {
        this.service = service;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public void setEndpoint(String endpoint) {
        this.endpoint = endpoint;
    }

    public Map<String, String> getHeaders() {
        if (headers == null) {
            headers = new HashMap<>();
        }
        return headers;
    }

    public void setHeaders(Map<String, String> headers) {
        this.headers = headers;
    }

    public PayloadType getPayloadType() {
        return payloadType;
    }

    public void setPayloadType(PayloadType payloadType) {
        this.payloadType = payloadType;
    }

    public Object getPayload() {
        return payload;
    }

    public void setPayload(Object payload) {
        if (payload == null) {
            return;
        }
        if (!(payload instanceof String) && !(payload instanceof byte[])) {
            throw new IllegalArgumentException("Data not a string or byte[] type: " + payload.getClass().getName());
        }
        this.payload = payload;
    }

    @Override
    public String toString() {
        return String.format(
            "WebSocketMessage{messageId[%s], type[%s], service[%s], endpoint[%s], headers[%s], payloadType[%s], payload[%s]}",
            messageId, type, service, endpoint, headers, payloadType, payload);
    }
}
