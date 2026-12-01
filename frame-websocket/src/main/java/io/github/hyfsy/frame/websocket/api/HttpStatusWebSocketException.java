
package io.github.hyfsy.frame.websocket.api;

import org.springframework.http.HttpStatus;

public class HttpStatusWebSocketException extends WebSocketException {

    private final HttpStatus httpStatus;

    public HttpStatusWebSocketException(HttpStatus httpStatus, String message) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public HttpStatusWebSocketException(HttpStatus httpStatus, String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = httpStatus;
    }

    public HttpStatus getHttpStatus() {
        return httpStatus;
    }
}
