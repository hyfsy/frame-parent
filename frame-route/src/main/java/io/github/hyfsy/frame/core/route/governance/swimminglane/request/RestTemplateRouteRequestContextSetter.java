
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.boot.web.client.RestTemplateCustomizer;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.web.client.RestTemplate;

import io.github.hyfsy.frame.core.route.web.UrlUtils;

public class RestTemplateRouteRequestContextSetter implements ClientHttpRequestInterceptor, RestTemplateCustomizer {

    @Override
    public void customize(RestTemplate restTemplate) {
        restTemplate.getInterceptors().add(this);
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
        throws IOException {
        return RouteRequestContext.with(new RestTemplateRouteRequest(request), () -> execution.execute(request, body));
    }

    private static class RestTemplateRouteRequest extends AbstractRouteRequest {

        private final HttpRequest request;

        public RestTemplateRouteRequest(HttpRequest request) {
            this.request = request;
        }

        @Override
        protected Map<String, List<String>> doGetHeaders() {
            return request.getHeaders();
        }

        @Override
        protected Map<String, List<String>> doGetCookies() {
            return UrlUtils.getCookies(getHeaders());
        }

        @Override
        protected Map<String, List<String>> doGetParameters() {
            return UrlUtils.getQueries(getURI());
        }

        @Override
        public URI getURI() {
            return request.getURI();
        }

        @Override
        public String getMethod() {
            return request.getMethodValue();
        }
    }
}
