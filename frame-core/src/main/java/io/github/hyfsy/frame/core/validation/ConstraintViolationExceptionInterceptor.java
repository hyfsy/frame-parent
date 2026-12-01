
package io.github.hyfsy.frame.core.validation;

import java.util.Arrays;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;

import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

import io.github.hyfsy.frame.api.validation.ErrorCodePayload;
import io.github.hyfsy.frame.api.validation.ErrorCodePayloadRegistry;
import org.springframework.beans.factory.BeanFactory;

public class ConstraintViolationExceptionInterceptor implements MethodInterceptor {

    private BeanFactory beanFactory;
    private volatile ErrorCodePayloadRegistry errorCodePayloadRegistry;

    public ConstraintViolationExceptionInterceptor(BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        try {
            return invocation.proceed();
        } catch (ConstraintViolationException e) {
            throw handleConstraintViolationException(e);
        }
    }

    public void setErrorCodePayloadRegistry(ErrorCodePayloadRegistry errorCodePayloadRegistry) {
        this.errorCodePayloadRegistry = errorCodePayloadRegistry;
    }

    public ErrorCodePayloadRegistry getErrorCodePayloadRegistry() {
        return errorCodePayloadRegistry;
    }

    private Throwable handleConstraintViolationException(ConstraintViolationException e) {
        ConstraintViolation<?> constraintViolation = e.getConstraintViolations().iterator().next();
        ErrorCodePayload errorCodePayload = ConstraintViolationUtils.getErrorCodePayload(constraintViolation, detectErrorCodePayloadRegistry());
        Throwable throwable = errorCodePayload.throwable(constraintViolation);
        StackTraceElement[] stackTrace = throwable.getStackTrace();
        throwable.setStackTrace(Arrays.copyOfRange(stackTrace, 6, stackTrace.length));
        return throwable;
    }

    private ErrorCodePayloadRegistry detectErrorCodePayloadRegistry() {
        if (errorCodePayloadRegistry == null) {
            errorCodePayloadRegistry = beanFactory.getBean(ErrorCodePayloadRegistry.class);
        }
        return errorCodePayloadRegistry;
    }
}
