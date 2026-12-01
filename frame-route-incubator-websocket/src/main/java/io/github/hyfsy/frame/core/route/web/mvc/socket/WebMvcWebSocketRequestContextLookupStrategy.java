
package io.github.hyfsy.frame.core.route.web.mvc.socket;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.core.route.spring.SingleLinkedMultiValueMapAdapter;
import io.github.hyfsy.frame.core.route.spring.SpringConstants;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.hyfsy.frame.core.route.web.RequestContextLookupStrategy;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketRequest;

public class WebMvcWebSocketRequestContextLookupStrategy implements RequestContextLookupStrategy<WebSocketRequest> {

    @Override
    public MultiValueMap<String, String> getHeaders(WebSocketRequest request) {
        return new SingleLinkedMultiValueMapAdapter<>(request.getMessage().getHeaders());
    }

    @Override
    public List<String> getHeader(WebSocketRequest request, String name) {
        String value = request.getMessage().getHeaders().get(name);
        if (value == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(value);
    }

    @Override
    public MultiValueMap<String, String> getCookies(WebSocketRequest request) {
        return SpringConstants.EMPTY_MULTI_VALUE_MAP;
    }

    @Override
    public List<String> getCookie(WebSocketRequest request, String name) {
        return Collections.emptyList();
    }

    @Override
    public MultiValueMap<String, String> getParameters(WebSocketRequest request) {
        return SpringConstants.EMPTY_MULTI_VALUE_MAP;
    }

    @Override
    public List<String> getParameter(WebSocketRequest request, String name) {
        return Collections.emptyList();
    }

    @Override
    public URI getURI(WebSocketRequest request) {
        URI uri = request.getSession().getRawSession().getUri();
        if (uri == null) {
            return null;
        }
        return UriComponentsBuilder.fromUri(uri)
            .path(request.getMessage().getService() + "/" + request.getMessage().getEndpoint()).build().toUri();
    }

    @Override
    public String getMethod(WebSocketRequest request) {
        return null;
    }
}
