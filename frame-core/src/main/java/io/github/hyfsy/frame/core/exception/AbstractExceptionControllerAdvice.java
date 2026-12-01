
package io.github.hyfsy.frame.core.exception;

import io.github.hyfsy.frame.api.ErrorCode;

public abstract class AbstractExceptionControllerAdvice {

    protected <T> ErrorResponse<T> errorResponse(ErrorCode errorCode) {
        return errorResponse(errorCode, (Object[])null);
    }

    protected <T> ErrorResponse<T> errorResponse(ErrorCode errorCode, Object... args) {
        ErrorResponse<T> response = ErrorResponse.of(errorCode, args);
        response = customErrorResponse(response);
        return response;
    }

    protected <T> ErrorResponse<T> customErrorResponse(ErrorResponse<T> response) {
        return response;
    }
}
