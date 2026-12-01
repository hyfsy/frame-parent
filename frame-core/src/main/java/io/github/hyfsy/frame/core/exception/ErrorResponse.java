
package io.github.hyfsy.frame.core.exception;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.model.ApiResultV4;
import io.github.hyfsy.frame.core.util.ApiResultV4Util;

public class ErrorResponse<T> extends ApiResultV4<T> {

    protected ErrorResponse() {
        super(null);
    }

    public static <T> ErrorResponse<T> of(ErrorCode errorCode, Object... args) {
        ErrorResponse<T> response = new ErrorResponse<>();
        ApiResultV4Util.mergeErrorCode(response, errorCode, args);
        return response;
    }

}
