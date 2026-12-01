
package io.github.hyfsy.frame.websocket.mvc;

import java.nio.ByteBuffer;

import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;

import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.codec.WebSocketMessageV1Codec;

public class WebMvcSocketMessageCodec implements WebSocketMessageCodec<WebSocketMessage<?>> {

    private final WebSocketMessageV1Codec codec = WebSocketMessageV1Codec.getInstance();

    @Override
    public WebSocketMessageV1 decode(WebSocketMessage<?> message) {
        if (message instanceof TextMessage) {
            return codec.decodeText(((TextMessage)message).getPayload());
        } else if (message instanceof BinaryMessage) {
            return codec.decodeBinary(((BinaryMessage)message).getPayload());
        }
        throw new UnsupportedOperationException(message.getClass().getName());
    }

    @Override
    public WebSocketMessage<?> encode(WebSocketMessageV1 webSocketMessageV1, Object hint) {
        Object data = webSocketMessageV1.getPayload();
        PayloadType payloadType = webSocketMessageV1.getPayloadType();
        if (payloadType == PayloadType.BINARY) {
            ByteBuffer byteBuffer = codec.encodeBinary(webSocketMessageV1);
            return new BinaryMessage(byteBuffer);
        } else if (payloadType == PayloadType.TEXT) {
            String json = codec.encodeText(webSocketMessageV1);
            return new TextMessage(json);
        }
        throw new UnsupportedOperationException(String.valueOf(data));
    }
}
