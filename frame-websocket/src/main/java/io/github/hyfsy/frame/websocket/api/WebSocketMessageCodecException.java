
package io.github.hyfsy.frame.websocket.api;

public class WebSocketMessageCodecException extends WebSocketException {
    public WebSocketMessageCodecException(String message) {
        super(message);
    }

    public WebSocketMessageCodecException(String message, Throwable cause) {
        super(message, cause);
    }
}
