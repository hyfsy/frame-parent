
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.web.reactive.function.client.*;

import io.github.hyfsy.frame.core.route.web.UrlUtils;

import reactor.core.publisher.Mono;

public class WebClientRouteRequestContextSetter implements WebClientCustomizer, ExchangeFilterFunction {

    @Override
    public void customize(WebClient.Builder webClientBuilder) {
        webClientBuilder.filter(this);
    }

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {
        return RouteRequestContext.with(new WebClientRouteRequest(request), () -> next.exchange(request));
    }

    private static class WebClientRouteRequest extends AbstractRouteRequest {

        private final ClientRequest request;

        public WebClientRouteRequest(ClientRequest request) {
            this.request = request;
        }

        @Override
        protected Map<String, List<String>> doGetHeaders() {
            return request.headers();
        }

        @Override
        protected Map<String, List<String>> doGetCookies() {
            return request.cookies();
        }

        @Override
        protected Map<String, List<String>> doGetParameters() {
            return UrlUtils.getQueries(getURI());
        }

        @Override
        public URI getURI() {
            return request.url();
        }

        @Override
        public String getMethod() {
            return request.method().name();
        }
    }
}
