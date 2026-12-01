
package io.github.hyfsy.frame.api.validation;

import io.github.hyfsy.frame.api.BusinessException;
import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.FrameErrorCode;

import javax.validation.ConstraintViolation;
import javax.validation.Payload;

public abstract class ErrorCodePayload implements Payload {

    public static final class Validation extends ErrorCodePayload {
        public static final ErrorCodePayload INSTANCE = new Validation();

        @Override
        public ErrorCode errorCode() {
            return FrameErrorCode.PARAM_VALIDATE_ERROR;
        }
    }

    public abstract ErrorCode errorCode();

    public Throwable throwable(ConstraintViolation<?> constraintViolation) {
        String errorMessage = constraintViolation.getRootBeanClass().getSimpleName() + "#" +
                constraintViolation.getPropertyPath().toString() + ": " + constraintViolation.getMessage();
        ErrorCode errorCode = errorCode();
        // TODO 怎么优化并兼容旧版本？
        return new BusinessException(errorCode, errorMessage, errorMessage);
    }
}
