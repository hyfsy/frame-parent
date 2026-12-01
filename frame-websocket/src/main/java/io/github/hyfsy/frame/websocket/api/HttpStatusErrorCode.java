
package io.github.hyfsy.frame.websocket.api;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;

import io.github.hyfsy.frame.api.ErrorCode;

public class HttpStatusErrorCode implements ErrorCode {

    private static final Map<HttpStatus, HttpStatusErrorCode> codeCache = new ConcurrentHashMap<>();

    private final HttpStatus httpStatus;
    private final int code;
    private final String msg;

    private HttpStatusErrorCode(HttpStatus httpStatus) {
        this.httpStatus = httpStatus;
        this.code = httpStatus.value();
        this.msg = httpStatus.getReasonPhrase();
    }

    public static HttpStatusErrorCode resolve(HttpStatus httpStatus) {
        return codeCache.computeIfAbsent(httpStatus, k -> {
            return new HttpStatusErrorCode(httpStatus);
        });
    }

    @Override
    public String name() {
        return httpStatus.name();
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getMsg() {
        return msg;
    }
}
