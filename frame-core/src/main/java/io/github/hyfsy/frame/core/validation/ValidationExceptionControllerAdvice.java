
package io.github.hyfsy.frame.core.validation;

import javax.annotation.Resource;
import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;

import io.github.hyfsy.frame.core.exception.AbstractExceptionControllerAdvice;
import io.github.hyfsy.frame.core.web.webmvc.WebMvcRequestParamBodyMethodProcessor;
import io.github.hyfsy.frame.core.util.ErrorCodeUtil;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.model.ApiResultV4;
import io.github.hyfsy.frame.api.validation.ErrorCodePayload;
import io.github.hyfsy.frame.api.validation.ErrorCodePayloadRegistry;
import io.github.hyfsy.frame.core.Loggers;

@Order(Ordered.LOWEST_PRECEDENCE - 100)
@RestControllerAdvice
public class ValidationExceptionControllerAdvice extends AbstractExceptionControllerAdvice {

    @Resource
    private ErrorCodePayloadRegistry errorCodePayloadRegistry;

    /**
     * @see org.springframework.web.method.annotation.ModelAttributeMethodProcessor
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(BindException.class)
    public ApiResultV4<?> handleBindException(BindException e) throws BindException {
        ObjectError objectError = e.getBindingResult().getAllErrors().get(0);
        if (!(objectError.contains(ConstraintViolation.class))) {
            throw e; // not handle
        }
        ConstraintViolation<?> constraintViolation = objectError.unwrap(ConstraintViolation.class);
        return handleConstraintViolationResponse(constraintViolation, e);
    }

    /**
     * @see org.springframework.validation.beanvalidation.MethodValidationInterceptor
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(ConstraintViolationException.class)
    public ApiResultV4<?> handleConstraintViolationException(ConstraintViolationException e) {
        ConstraintViolation<?> constraintViolation = e.getConstraintViolations().iterator().next();
        return handleConstraintViolationResponse(constraintViolation, e);
    }

    /**
     * @see org.springframework.web.servlet.mvc.method.annotation.RequestResponseBodyMethodProcessor
     * @see WebMvcRequestParamBodyMethodProcessor
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResultV4<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e)
        throws MethodArgumentNotValidException {
        ObjectError objectError = e.getBindingResult().getAllErrors().get(0);
        if (!(objectError.contains(ConstraintViolation.class))) {
            throw e; // not handle
        }
        ConstraintViolation<?> constraintViolation = objectError.unwrap(ConstraintViolation.class);
        return handleConstraintViolationResponse(constraintViolation, e);
    }

    private ApiResultV4<?> handleConstraintViolationResponse(ConstraintViolation<?> constraintViolation, Exception e) {
        Loggers.API.error("Parameter validate failed", e);
        ErrorCodePayload errorCodePayload =
            ConstraintViolationUtils.getErrorCodePayload(constraintViolation, errorCodePayloadRegistry);
        String message = constraintViolation.getMessage();
        String propertyPath = constraintViolation.getPropertyPath().toString();
        String errorInfo = propertyPath + message;
        ErrorCode errorCode = errorCodePayload.errorCode();
        return errorResponse(ErrorCodeUtil.changeErrorInfo(errorCode, errorInfo));
    }

}
