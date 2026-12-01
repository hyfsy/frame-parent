
package io.github.hyfsy.frame.core.web.webflux;

import java.util.List;

import org.springframework.core.MethodParameter;
import org.springframework.core.ReactiveAdapterRegistry;
import org.springframework.http.codec.HttpMessageReader;
import org.springframework.web.reactive.BindingContext;
import org.springframework.web.reactive.result.method.annotation.AbstractMessageReaderArgumentResolver;
import org.springframework.web.server.ServerWebExchange;

import io.github.hyfsy.frame.api.RequestParamBody;

import reactor.core.publisher.Mono;

public class WebFluxRequestParamBodyMethodProcessor extends AbstractMessageReaderArgumentResolver {

    public WebFluxRequestParamBodyMethodProcessor(List<HttpMessageReader<?>> messageReaders,
        ReactiveAdapterRegistry adapterRegistry) {
        super(messageReaders, adapterRegistry);
    }

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        return parameter.hasParameterAnnotation(RequestParamBody.class);
    }

    @Override
    public Mono<Object> resolveArgument(MethodParameter parameter, BindingContext bindingContext,
        ServerWebExchange exchange) {
        RequestParamBody requestParamBody = parameter.getParameterAnnotation(RequestParamBody.class);
        boolean required = checkRequired(parameter);
        boolean escape = requestParamBody == null || requestParamBody.escape();
        WebFluxRequestParamBodyServletServerHttpRequest inputMessage =
            new WebFluxRequestParamBodyServletServerHttpRequest(exchange.getRequest(),
                parameter.getNestedGenericParameterType(), required, escape);
        ServerWebExchange newExchange = exchange.mutate().request(inputMessage).build();
        return readBody(parameter, required, bindingContext, newExchange);
    }

    protected boolean checkRequired(MethodParameter parameter) {
        // 暂时不用，默认返回空对象，不返回null @see #EMPTY_BODY
        // RequestParamBody requestParamBody = parameter.getParameterAnnotation(RequestParamBody.class);
        // return (requestParamBody != null && requestParamBody.required() && !parameter.isOptional());
        return false;
    }
}
