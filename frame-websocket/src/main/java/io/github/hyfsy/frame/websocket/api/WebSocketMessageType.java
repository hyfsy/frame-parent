
package io.github.hyfsy.frame.websocket.api;

public enum WebSocketMessageType {
    REQ, //
    RESP, //
    PING, //
    PONG, //
    CLOSE, // service level
    CHANNEL_CLOSE, // endpoint level
    ;
}
