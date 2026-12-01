
package io.github.hyfsy.frame.core.web.webflux;

import java.io.IOException;
import java.lang.reflect.Type;

import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferFactory;
import org.springframework.core.io.buffer.DefaultDataBufferFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;

import io.github.hyfsy.frame.core.web.RequestParamBodyUtils;

import reactor.core.publisher.Flux;

public class WebFluxRequestParamBodyServletServerHttpRequest extends ServerHttpRequestDecorator {

    public static final DefaultDataBufferFactory sharedInstance = new DefaultDataBufferFactory();
    private DataBufferFactory bufferFactory = sharedInstance;

    private final Type paramType;
    private final boolean required; // 暂时不用，默认返回空对象，不返回null @see #EMPTY_BODY
    private final boolean escape;

    public WebFluxRequestParamBodyServletServerHttpRequest(ServerHttpRequest delegate, Type paramType,
        boolean required, boolean escape) {
        super(delegate);
        this.paramType = paramType;
        this.required = required;
        this.escape = escape;
    }

    @Override
    public HttpMethod getMethod() {
        return RequestParamBodyUtils.getSupportMethod();
    }

    @Override
    public HttpHeaders getHeaders() {
        return RequestParamBodyUtils.getHttpHeaders(super.getHeaders());
    }

    @Override
    public String getMethodValue() {
        return RequestParamBodyUtils.getSupportMethod().name();
    }

    @Override
    public Flux<DataBuffer> getBody() {
        try {
            byte[] body = RequestParamBodyUtils.getBodyFromParametersList(getQueryParams(), paramType, required, escape);
            DataBuffer dataBuffer = bufferFactory.allocateBuffer(body.length);
            dataBuffer.write(body);
            return Flux.just(dataBuffer);
        } catch (IOException e) {
            return Flux.error(e);
        }
    }
}
