
package io.github.hyfsy.frame.websocket.api;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.I18N;
import io.github.hyfsy.frame.api.model.ApiResultV4;

import java.util.HashMap;
import java.util.Map;

public class WebSocketResponse<T> extends ApiResultV4<T> implements WebSocketHeadersAware {

    private static final long serialVersionUID = 1L;

    private Map<String, String> headers; // no need serialize

    protected WebSocketResponse() {
        this(null);
    }

    protected WebSocketResponse(T data) {
        super(data);
    }

    public static WebSocketResponse<Void> success() {
        return new WebSocketResponse<>();
    }

    public static <T> WebSocketResponse<T> success(T data) {
        return new WebSocketResponse<>(data);
    }

    @Deprecated
    public static <T> WebSocketResponse<T> failed(ErrorCode errorCode, String errorInfo) {
        return failed(errorCode.getCode(), errorCode.name(), errorInfo);
    }

    @Deprecated
    public static <T> WebSocketResponse<T> failed(int errorCode, String errorMessage, String errorInfo) {
        WebSocketResponse<T> response = new WebSocketResponse<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode).setErrorMessage(errorMessage)
            .setErrorInfo(errorInfo);
        return response;
    }

    public static <T> WebSocketResponse<T> failed(ErrorCode errorCode) {
        return failed(errorCode, (Object[])null);
    }

    public static <T> WebSocketResponse<T> failed(ErrorCode errorCode, Object... args) {
        WebSocketResponse<T> response = new WebSocketResponse<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode.getCode()).setErrorMessage(errorCode.name())
            .setErrorInfo(I18N.getMessage(errorCode, args));
        return response;
    }

    public WebSocketResponse<T> addHeader(String name, String value) {
        headers().put(name, value);
        return this;
    }

    public WebSocketResponse<T> addHeaders(Map<String, String> headers) {
        headers().putAll(headers);
        return this;
    }

    @Override
    public Map<String, String> headers() {
        if (this.headers == null) {
            this.headers = new HashMap<>();
        }
        return headers;
    }
}
