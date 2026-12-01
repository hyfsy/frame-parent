

package io.github.hyfsy.frame.core.route.web.reactor;

import java.security.Principal;
import java.util.function.Consumer;

import io.github.hyfsy.frame.core.route.RouteContext;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.util.Assert;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebExchangeDecorator;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import reactor.core.publisher.Mono;

/**
 * @author hyf
 * @since 1.0.0
 */
public class RouteContextWebFilter implements WebFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerWebExchange newExchange = new RouteServerWebExchange(exchange);
        RouteContext.get().setRequest(newExchange);
        RouteDataBinder.bindList(k -> newExchange.getRequest().getHeaders().get(k));
        return chain.filter(newExchange).doFinally(e -> RouteDataBinder.unbind());
    }

    private static class RouteServerWebExchange extends ServerWebExchangeDecorator {

        protected RouteServerWebExchange(ServerWebExchange delegate) {
            super(delegate);
        }

        @Override
        public Builder mutate() {
            return new RouteServerWebExchangeBuilder(getDelegate().mutate());
        }
    }

    private static class ServerWebExchangeBuilderDecorator implements ServerWebExchange.Builder {

        private final ServerWebExchange.Builder delegate;

        protected ServerWebExchangeBuilderDecorator(ServerWebExchange.Builder delegate) {
            Assert.notNull(delegate, "ServerWebExchange.Builder 'delegate' is required.");
            this.delegate = delegate;
        }

        public ServerWebExchange.Builder getDelegate() {
            return this.delegate;
        }

        // ServerWebExchange.Builder delegation methods...

        @Override
        public ServerWebExchange.Builder request(Consumer<ServerHttpRequest.Builder> requestBuilderConsumer) {
            return getDelegate().request(requestBuilderConsumer);
        }

        @Override
        public ServerWebExchange.Builder request(ServerHttpRequest request) {
            return getDelegate().request(request);
        }

        @Override
        public ServerWebExchange.Builder response(ServerHttpResponse response) {
            return getDelegate().response(response);
        }

        @Override
        public ServerWebExchange.Builder principal(Mono<Principal> principalMono) {
            return getDelegate().principal(principalMono);
        }

        @Override
        public ServerWebExchange build() {
            return getDelegate().build();
        }
    }

    private static class RouteServerWebExchangeBuilder extends ServerWebExchangeBuilderDecorator {

        protected RouteServerWebExchangeBuilder(ServerWebExchange.Builder delegate) {
            super(delegate);
        }

        // request(Consumer<ServerHttpRequest.Builder> requestBuilderConsumer)最终会路由到下面的方法，就不重写该方法了

        @Override
        public ServerWebExchange.Builder request(ServerHttpRequest request) {
            super.request(request); // 不返回delegate
            return this;
        }

        @Override
        public ServerWebExchange.Builder response(ServerHttpResponse response) {
            super.response(response); // 不返回delegate
            return this;
        }

        @Override
        public ServerWebExchange.Builder principal(Mono<Principal> principalMono) {
            super.principal(principalMono); // 不返回delegate
            return this;
        }

        @Override
        public ServerWebExchange build() {
            ServerWebExchange exchange = new RouteServerWebExchange(super.build());
            RouteContext.get().setRequest(exchange);
            return exchange;
        }
    }
}
