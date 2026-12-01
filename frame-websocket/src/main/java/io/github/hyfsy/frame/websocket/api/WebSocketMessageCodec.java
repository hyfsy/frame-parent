
package io.github.hyfsy.frame.websocket.api;

public interface WebSocketMessageCodec<M> {
    M encode(WebSocketMessageV1 message, Object hint) throws WebSocketMessageCodecException;

    WebSocketMessageV1 decode(M message) throws WebSocketMessageCodecException;
}
