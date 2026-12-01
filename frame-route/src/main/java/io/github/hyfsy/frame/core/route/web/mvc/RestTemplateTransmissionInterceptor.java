

package io.github.hyfsy.frame.core.route.web.mvc;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.TransmissionProviderManager;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * @author hyf
 * @since 1.0.0
 */
public class RestTemplateTransmissionInterceptor implements ClientHttpRequestInterceptor {

    @Autowired
    private TransmissionProviderManager transmissionProviderManager;

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    public ClientHttpResponse intercept(HttpRequest httpRequest, byte[] bytes, ClientHttpRequestExecution execution)
        throws IOException {

        applyHeaders(httpRequest);
        applyCookies(httpRequest);
        httpRequest = applyParameters(httpRequest);
        applyDefaultHeader(httpRequest);

        return execution.execute(httpRequest, bytes);
    }

    private void applyDefaultHeader(HttpRequest request) {
        RouteDataBinder.rebind((k, v) -> request.getHeaders().add(k, v));
    }

    private void applyHeaders(HttpRequest request) {
        List<String> headerNames = transmissionProviderManager.getHeaderNames();
        if (CollectionUtils.isEmpty(headerNames)) {
            return;
        }

        for (String name : headerNames) {
            List<String> values = requestContextProvider.getHeader(name);
            if (!CollectionUtils.isEmpty(values)) {
                request.getHeaders().addAll(name, values);
            }
        }
    }

    private void applyCookies(HttpRequest request) {
        List<String> cookieNames = transmissionProviderManager.getCookieNames();
        if (CollectionUtils.isEmpty(cookieNames)) {
            return;
        }

        MultiValueMap<String, String> cookies = requestContextProvider.getCookies();

        List<String> cookieItems = new ArrayList<>();
        for (String name : cookieNames) {
            List<String> values = cookies.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                for (String v : values) {
                    cookieItems.add(name + "=" + v);
                }
            }
        }

        Collection<String> originCookies = request.getHeaders().get(HttpHeaders.COOKIE);
        if (!CollectionUtils.isEmpty(originCookies)) {
            cookieItems.add(0, originCookies.iterator().next());
        }

        if (!CollectionUtils.isEmpty(cookieItems)) {
            request.getHeaders().set(HttpHeaders.COOKIE, String.join("; ", cookieItems));
        }
    }

    private HttpRequest applyParameters(HttpRequest request) {

        List<String> parameterNames = transmissionProviderManager.getParameterNames();
        if (CollectionUtils.isEmpty(parameterNames)) {
            return request;
        }

        MultiValueMap<String, String> parameters = requestContextProvider.getParameters();
        MultiValueMap<String, String> queryParams = new LinkedMultiValueMap<>(parameterNames.size());
        for (String name : parameterNames) {
            List<String> values = parameters.get(name);
            if (!CollectionUtils.isEmpty(values)) {
                queryParams.addAll(name, values);
            }
        }
        URI newUri = UriComponentsBuilder.fromUri(request.getURI()).queryParams(queryParams).build().toUri();

        return new HttpRequest() {
            @Override
            public String getMethodValue() {
                return request.getMethodValue();
            }

            @Override
            public URI getURI() {
                return newUri;
            }

            @Override
            public HttpHeaders getHeaders() {
                return request.getHeaders();
            }
        };
    }
}
