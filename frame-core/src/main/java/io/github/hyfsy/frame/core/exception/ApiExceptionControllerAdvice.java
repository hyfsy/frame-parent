
package io.github.hyfsy.frame.core.exception;

import io.github.hyfsy.frame.core.util.ErrorCodeUtil;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.hyfsy.frame.api.ApiException;
import io.github.hyfsy.frame.api.model.ApiResultV4;
import io.github.hyfsy.frame.core.Loggers;

@Order(Ordered.LOWEST_PRECEDENCE - 500)
@RestControllerAdvice
public class ApiExceptionControllerAdvice extends AbstractExceptionControllerAdvice {

    @ResponseStatus(HttpStatus.OK)
    @ExceptionHandler(ApiException.class)
    public ApiResultV4<?> handleApiException(ApiException e) {
        Loggers.API.error("接口执行出错！", e.getCause());
        ErrorResponse<?> response =
            errorResponse(ErrorCodeUtil.createErrorCode(e.getErrorCode(), e.getErrorMessage(), e.getErrorInfo()));
        response.setApiId(e.getApiId());
        return response;
    }
}
