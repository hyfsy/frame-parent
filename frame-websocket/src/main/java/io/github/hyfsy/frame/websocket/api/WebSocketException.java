
package io.github.hyfsy.frame.websocket.api;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

public class WebSocketException extends FrameRuntimeException {

    public WebSocketException(String message) {
        super(message);
    }

    public WebSocketException(String message, Throwable cause) {
        super(message, cause);
    }
}
