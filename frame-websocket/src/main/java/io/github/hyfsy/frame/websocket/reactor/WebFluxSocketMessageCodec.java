
package io.github.hyfsy.frame.websocket.reactor;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.socket.WebSocketMessage;

import io.github.hyfsy.frame.websocket.api.PayloadType;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodecException;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import io.github.hyfsy.frame.websocket.codec.WebSocketMessageV1Codec;

@Component
public class WebFluxSocketMessageCodec implements WebSocketMessageCodec<WebSocketMessage> {

    private final WebSocketMessageV1Codec codec = WebSocketMessageV1Codec.getInstance();

    @Override
    public WebSocketMessageV1 decode(WebSocketMessage message) {
        try {
            if (message.getType() == WebSocketMessage.Type.TEXT) {
                return codec.decodeText(message.getPayloadAsText());
            } else if (message.getType() == WebSocketMessage.Type.BINARY) {
                return codec.decodeBinary(message.getPayload().asByteBuffer());
            }
            throw new UnsupportedOperationException(message.getType().name());
        } catch (Exception e) {
            throw new WebSocketMessageCodecException("WebSocketMessage decode failed", e);
        }
    }

    @Override
    public WebSocketMessage encode(WebSocketMessageV1 webSocketMessageV1, Object hint) {
        if (!(hint instanceof DataBufferFactory)) {
            throw new IllegalArgumentException("hint not a DataBufferFactory");
        }
        DataBufferFactory factory = (DataBufferFactory)hint;
        PayloadType payloadType = webSocketMessageV1.getPayloadType();
        if (payloadType == PayloadType.BINARY) {
            ByteBuffer byteBuffer = codec.encodeBinary(webSocketMessageV1);
            return new WebSocketMessage(WebSocketMessage.Type.BINARY, factory.wrap(byteBuffer));
        } else if (payloadType == PayloadType.TEXT) {
            String json = codec.encodeText(webSocketMessageV1);
            return new WebSocketMessage(WebSocketMessage.Type.TEXT,
                factory.wrap(json.getBytes(StandardCharsets.UTF_8)));
        }
        throw new UnsupportedOperationException(payloadType.name());
    }

}
