
package io.github.hyfsy.frame.api.model;

import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.I18N;

public class ListResponse<T> extends ApiResultV4<List<T>> {

    private static final long serialVersionUID = 1L;

    private ListResponse() {
        this(null);
    }

    private ListResponse(List<T> data) {
        super(data);
    }

    public static <T> ListResponse<T> success() {
        return success(null);
    }

    public static <T> ListResponse<T> success(List<T> data) {
        return new ListResponse<>(data);
    }

    @Deprecated
    public static <T> ListResponse<T> failed(ErrorCode errorCode, String errorInfo) {
        return failed(errorCode.getCode(), errorCode.name(), errorInfo);
    }

    @Deprecated
    public static <T> ListResponse<T> failed(int errorCode, String errorMessage, String errorInfo) {
        ListResponse<T> response = new ListResponse<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode).setErrorMessage(errorMessage)
            .setErrorInfo(errorInfo);
        return response;
    }

    public static <T> ListResponse<T> failed(ErrorCode errorCode) {
        return failed(errorCode, (Object[])null);
    }

    public static <T> ListResponse<T> failed(ErrorCode errorCode, Object... args) {
        ListResponse<T> response = new ListResponse<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode.getCode()).setErrorMessage(errorCode.name())
            .setErrorInfo(I18N.getMessage(errorCode, args));
        return response;
    }

    public List<T> getData() {
        if (null == data) {
            return Collections.emptyList();
        }
        return data;
    }
}
