
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import io.github.hyfsy.frame.core.route.feign.AbstractClientDecorator;
import io.github.hyfsy.frame.core.route.feign.FeignClientDecorator;
import io.github.hyfsy.frame.core.route.web.UrlUtils;

import feign.Client;
import feign.Request;
import feign.Response;

public class FeignRouteRequestContextSetter implements FeignClientDecorator {

    @Override
    public Client decorate(Client delegate) {
        return new FeignRequestContextClient(delegate);
    }

    private static class FeignRequestContextClient extends AbstractClientDecorator {

        public FeignRequestContextClient(Client delegate) {
            super(delegate);
        }

        @Override
        public Response execute(Request request, Request.Options options) throws IOException {
            return RouteRequestContext.with(new FeignRouteRequest(request),
                () -> getDelegate().execute(request, options));
        }
    }

    private static class FeignRouteRequest extends AbstractRouteRequest {

        private final Request request;

        public FeignRouteRequest(Request request) {
            this.request = request;
        }

        @Override
        protected Map<String, List<String>> doGetHeaders() {
            Map<String, Collection<String>> headers = request.headers();
            MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
            headers.forEach((k, v) -> map.put(k, new ArrayList<>(v)));
            return map;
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
            return UrlUtils.getURI(request.url());
        }

        @Override
        public String getMethod() {
            return request.httpMethod().name();
        }
    }
}