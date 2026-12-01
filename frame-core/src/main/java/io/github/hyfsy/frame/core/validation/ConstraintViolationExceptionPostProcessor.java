
package io.github.hyfsy.frame.core.validation;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.aop.Pointcut;
import org.springframework.aop.framework.autoproxy.AbstractBeanFactoryAwareAdvisingPostProcessor;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.core.Ordered;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.validation.beanvalidation.MethodValidationPostProcessor;

import java.lang.annotation.Annotation;
import java.lang.reflect.Field;

public class ConstraintViolationExceptionPostProcessor extends AbstractBeanFactoryAwareAdvisingPostProcessor {

    private static final Log LOG = LogFactory.getLog(ConstraintViolationExceptionPostProcessor.class);

    private Class<? extends Annotation> validatedAnnotationType = Validated.class;

    public ConstraintViolationExceptionPostProcessor(MethodValidationPostProcessor methodValidationPostProcessor) {
        initValidatedAnnotationType(methodValidationPostProcessor);
    }

    @SuppressWarnings("unchecked")
    private void initValidatedAnnotationType(MethodValidationPostProcessor methodValidationPostProcessor) {
        if (methodValidationPostProcessor == null) {
            return;
        }
        try {
            Field validatedAnnotationType = ReflectionUtils.findField(MethodValidationPostProcessor.class, "validatedAnnotationType");
            ReflectionUtils.makeAccessible(validatedAnnotationType);
            setValidatedAnnotationType((Class<? extends Annotation>) ReflectionUtils.getField(validatedAnnotationType, methodValidationPostProcessor));
        } catch (Throwable ignored) {
            // processor not exists
            LOG.warn("Failed to get validatedAnnotationType from MethodValidationPostProcessor, fallback to use '@" + Validated.class.getName() + "'.");
        }
    }

    public void setValidatedAnnotationType(Class<? extends Annotation> validatedAnnotationType) {
        Assert.notNull(validatedAnnotationType, "'validatedAnnotationType' must not be null");
        this.validatedAnnotationType = validatedAnnotationType;
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 100;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) {
        super.setBeanFactory(beanFactory);
        Pointcut pointcut = new AnnotationMatchingPointcut(this.validatedAnnotationType, true);
        ConstraintViolationExceptionInterceptor constraintViolationExceptionInterceptor =
                new ConstraintViolationExceptionInterceptor(beanFactory);
        this.advisor = new DefaultPointcutAdvisor(pointcut, constraintViolationExceptionInterceptor);
    }
}
