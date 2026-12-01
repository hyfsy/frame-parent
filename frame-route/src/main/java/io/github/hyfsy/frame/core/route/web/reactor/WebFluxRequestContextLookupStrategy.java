package io.github.hyfsy.frame.core.route.web.reactor;

import io.github.hyfsy.frame.core.route.web.RequestContextLookupStrategy;
import org.springframework.http.HttpCookie;
import org.springframework.util.CollectionUtils;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ServerWebExchange;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class WebFluxRequestContextLookupStrategy implements RequestContextLookupStrategy<ServerWebExchange> {

    @Override
    public MultiValueMap<String, String> getHeaders(ServerWebExchange request) {
        return request.getRequest().getHeaders();
    }

    @Override
    public List<String> getHeader(ServerWebExchange request, String name) {
        return getHeaders(request).getOrDefault(name, Collections.emptyList());
    }

    @Override
    public MultiValueMap<String, String> getCookies(ServerWebExchange request) {
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        request.getRequest().getCookies()
                .forEach((k, l) -> map.put(k, l.stream().map(HttpCookie::getValue).collect(Collectors.toList())));
        return map;
    }

    @Override
    public List<String> getCookie(ServerWebExchange request, String name) {
        List<HttpCookie> httpCookies = request.getRequest().getCookies().get(name);
        if (CollectionUtils.isEmpty(httpCookies)) {
            return Collections.emptyList();
        }
        return httpCookies.stream().map(HttpCookie::getValue).collect(Collectors.toList());
    }

    @Override
    public MultiValueMap<String, String> getParameters(ServerWebExchange request) {
        return request.getRequest().getQueryParams();
    }

    @Override
    public List<String> getParameter(ServerWebExchange request, String name) {
        return request.getRequest().getQueryParams().getOrDefault(name, Collections.emptyList());
    }

    @Override
    public URI getURI(ServerWebExchange request) {
        return request.getRequest().getURI();
    }

    @Override
    public String getMethod(ServerWebExchange request) {
        return request.getRequest().getMethodValue();
    }
}
