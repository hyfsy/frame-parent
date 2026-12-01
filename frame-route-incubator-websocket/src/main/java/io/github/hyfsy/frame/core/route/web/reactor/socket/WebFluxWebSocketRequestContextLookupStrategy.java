
package io.github.hyfsy.frame.core.route.web.reactor.socket;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.core.route.spring.SingleLinkedMultiValueMapAdapter;
import io.github.hyfsy.frame.core.route.spring.SpringConstants;
import org.springframework.util.MultiValueMap;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.hyfsy.frame.core.route.web.RequestContextLookupStrategy;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebRequest;

public class WebFluxWebSocketRequestContextLookupStrategy implements RequestContextLookupStrategy<WebSocketWebRequest> {

    @Override
    public MultiValueMap<String, String> getHeaders(WebSocketWebRequest request) {
        return new SingleLinkedMultiValueMapAdapter<>(request.getMessage().getHeaders());
    }

    @Override
    public List<String> getHeader(WebSocketWebRequest request, String name) {
        String value = request.getMessage().getHeaders().get(name);
        if (value == null) {
            return Collections.emptyList();
        }
        return Collections.singletonList(value);
    }

    @Override
    public MultiValueMap<String, String> getCookies(WebSocketWebRequest request) {
        return SpringConstants.EMPTY_MULTI_VALUE_MAP;
    }

    @Override
    public List<String> getCookie(WebSocketWebRequest request, String name) {
        return Collections.emptyList();
    }

    @Override
    public MultiValueMap<String, String> getParameters(WebSocketWebRequest request) {
        return SpringConstants.EMPTY_MULTI_VALUE_MAP;
    }

    @Override
    public List<String> getParameter(WebSocketWebRequest request, String name) {
        return Collections.emptyList();
    }

    @Override
    public URI getURI(WebSocketWebRequest request) {
        URI uri = request.getSession().getRawSession().getHandshakeInfo().getUri();
        return UriComponentsBuilder.fromUri(uri)
            .path(request.getMessage().getService() + "/" + request.getMessage().getEndpoint()).build().toUri();
    }

    @Override
    public String getMethod(WebSocketWebRequest request) {
        return null;
    }
}
