
package io.github.hyfsy.frame.core.web.feign;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import org.springframework.cloud.openfeign.AnnotatedParameterProcessor;

import io.github.hyfsy.frame.api.RequestParamBody;

import feign.MethodMetadata;

public class RequestParamBodyAnnotatedParameterProcessor implements AnnotatedParameterProcessor {

    private static final Class<RequestParamBody> ANNOTATION = RequestParamBody.class;

    @Override
    public Class<? extends Annotation> getAnnotationType() {
        return ANNOTATION;
    }

    @Override
    public boolean processArgument(AnnotatedParameterContext context, Annotation annotation, Method method) {
        int parameterIndex = context.getParameterIndex();

        MethodMetadata data = context.getMethodMetadata();
        if (data.queryMapIndex() == null) {
            data.queryMapIndex(parameterIndex);
            // data.queryMapEncoded(RequestParamBody.class.cast(annotation).encoded());
        }

        return true;
    }
}
