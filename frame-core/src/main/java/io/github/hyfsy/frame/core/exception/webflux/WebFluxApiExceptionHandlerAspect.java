
package io.github.hyfsy.frame.core.exception.webflux;

import org.aspectj.lang.ProceedingJoinPoint;

import io.github.hyfsy.frame.api.ApiExceptionHandler;
import io.github.hyfsy.frame.api.model.ApiResultV4;
import io.github.hyfsy.frame.core.exception.ApiExceptionHandlerAspect;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public class WebFluxApiExceptionHandlerAspect extends ApiExceptionHandlerAspect {

    // void ...
    // @Override
    // protected boolean support(ProceedingJoinPoint pjp) {
    //     Class<?> returnType = getReturnType(pjp);
    //     return returnType != null && (Mono.class.isAssignableFrom(returnType) || Flux.class.isAssignableFrom(returnType)
    //         || ApiResultV4.class.isAssignableFrom(returnType));
    // }

    @Override
    protected Object execute(ProceedingJoinPoint pjp, ApiExceptionHandler annotation) throws Throwable {
        Object result = super.execute(pjp, annotation);
        if (result instanceof Mono) {
            return ((Mono<ApiResultV4<?>>)result).doOnNext(response -> setApiId(response, annotation));
        } else if (result instanceof Flux) {
            return ((Flux<ApiResultV4<?>>)result).doOnNext(response -> setApiId(response, annotation));
        }
        return result;
    }

}
