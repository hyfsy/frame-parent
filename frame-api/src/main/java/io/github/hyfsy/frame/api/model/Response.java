

package io.github.hyfsy.frame.api.model;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.I18N;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class Response<T> extends ApiResultV4<T> {

    private static final long serialVersionUID = 1L;

    private Response() {
        this(null);
    }

    private Response(T data) {
        super(data);
    }

    public static Response<Void> success() {
        return new Response<>();
    }

    public static <T> Response<T> success(T data) {
        return new Response<>(data);
    }

    @Deprecated
    public static <T> Response<T> failed(ErrorCode errorCode, String errorInfo) {
        return failed(errorCode.getCode(), errorCode.name(), errorInfo);
    }

    @Deprecated
    public static <T> Response<T> failed(int errorCode, String errorMessage, String errorInfo) {
        Response<T> response = new Response<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode).setErrorMessage(errorMessage)
            .setErrorInfo(errorInfo);
        return response;
    }

    public static <T> Response<T> failed(ErrorCode errorCode) {
        return failed(errorCode, (Object[]) null);
    }

    public static <T> Response<T> failed(ErrorCode errorCode, Object... args) {
        Response<T> response = new Response<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode.getCode()).setErrorMessage(errorCode.name())
            .setErrorInfo(I18N.getMessage(errorCode, args));
        return response;
    }

}
