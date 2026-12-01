
package io.github.hyfsy.frame.core.web.webmvc;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;

import javax.servlet.http.HttpServletRequest;

import io.github.hyfsy.frame.core.web.RequestParamBodyUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.ServletServerHttpRequest;

public class WebMvcRequestParamBodyServletServerHttpRequest extends ServletServerHttpRequest {

    private final Type paramType;
    private final boolean required;
    private final boolean escape;

    public WebMvcRequestParamBodyServletServerHttpRequest(HttpServletRequest servletRequest, Type paramType,
        boolean required, boolean escape) {
        super(servletRequest);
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
    public InputStream getBody() throws IOException {
        return new ByteArrayInputStream(RequestParamBodyUtils
            .getBodyFromParametersArray(getServletRequest().getParameterMap(), paramType, required, escape));
    }
}
