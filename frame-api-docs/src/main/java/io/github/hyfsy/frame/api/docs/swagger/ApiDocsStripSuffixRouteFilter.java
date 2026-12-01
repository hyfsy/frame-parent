

package io.github.hyfsy.frame.api.docs.swagger;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.addOriginalRequestUrl;

import java.net.URI;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import org.springdoc.core.Constants;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * 路由到对应服务的api-docs前删除路由路径
 *
 * @author hyf
 * @since 1.0.0
 */
public class ApiDocsStripSuffixRouteFilter implements GlobalFilter, Ordered {

    @Value(Constants.API_DOCS_URL)
    private String url;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

        ServerHttpRequest req = exchange.getRequest();
        String path = req.getURI().getRawPath();

        if (!path.startsWith(url + AntPathMatcher.DEFAULT_PATH_SEPARATOR)) {
            return chain.filter(exchange);
        }

        String regexp = url + AntPathMatcher.DEFAULT_PATH_SEPARATOR + "(?<path>.*)";
        String replacement = ("$\\{path}" + url).replace("$\\", "$");

        addOriginalRequestUrl(exchange, req.getURI());
        String newPath = path.replaceAll(regexp, replacement);

        ServerHttpRequest request = req.mutate().uri(URI.create(OpenApiConstant.SUPPORT_SCHEME + "://" + newPath)).build();

        exchange.getAttributes().put(GATEWAY_REQUEST_URL_ATTR, request.getURI());

        return chain.filter(exchange.mutate().request(request).build());
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 1000;
    }
}
