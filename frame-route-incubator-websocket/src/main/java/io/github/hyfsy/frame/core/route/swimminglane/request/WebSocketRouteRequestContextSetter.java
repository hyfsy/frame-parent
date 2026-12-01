
package io.github.hyfsy.frame.core.route.swimminglane.request;

import java.net.URI;
import java.util.List;
import java.util.Map;

import io.github.hyfsy.frame.core.route.governance.swimminglane.request.AbstractRouteRequest;
import io.github.hyfsy.frame.core.route.governance.swimminglane.request.RouteRequestContext;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import io.github.hyfsy.frame.core.route.web.UrlUtils;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryExecution;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryInterceptor;

public class WebSocketRouteRequestContextSetter implements WebSocketServiceDiscoveryInterceptor {

    @Override
    public URI intercept(URI uri, HttpHeaders headers, String serviceId, String serviceEndpoint,
        WebSocketServiceDiscoveryExecution execution) {
        URI webSocketServiceURI = RouteRequestContext.with(new WebSocketRouteRequest(uri, headers),
                () -> execution.execute(uri, headers, serviceId, serviceEndpoint));
        return webSocketServiceURI;
    }

    public static class WebSocketRouteRequest extends AbstractRouteRequest {

        private final URI uri;
        private final HttpHeaders headers;

        public WebSocketRouteRequest(URI uri, HttpHeaders headers) {
            this.uri = uri;
            this.headers = headers;
        }

        @Override
        public String getMethod() {
            return HttpMethod.GET.name();
        }

        @Override
        public URI getURI() {
            return uri;
        }

        @Override
        protected Map<String, List<String>> doGetHeaders() {
            return headers;
        }

        @Override
        protected Map<String, List<String>> doGetCookies() {
            return UrlUtils.getCookies(getHeaders());
        }

        @Override
        protected Map<String, List<String>> doGetParameters() {
            return UrlUtils.getQueries(getURI());
        }
    }
}
