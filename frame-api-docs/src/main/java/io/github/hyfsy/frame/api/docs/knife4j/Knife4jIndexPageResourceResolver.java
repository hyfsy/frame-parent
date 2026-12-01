

package io.github.hyfsy.frame.api.docs.knife4j;

import java.util.List;

import io.github.hyfsy.frame.api.docs.constant.OpenApiConstant;
import org.springframework.core.io.Resource;
import org.springframework.web.reactive.resource.ResourceResolver;
import org.springframework.web.reactive.resource.ResourceResolverChain;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

/**
 * @author hyf
 * @since 1.0.0
 */
public class Knife4jIndexPageResourceResolver implements ResourceResolver {

    @Override
    public Mono<Resource> resolveResource(ServerWebExchange exchange, String requestPath, List<? extends Resource> locations, ResourceResolverChain chain) {
        Mono<Resource> resolved = chain.resolveResource(exchange, requestPath, locations);
        if (!Mono.empty().equals(resolved)) {
            String webJarResourcePath = findResourcePath(requestPath);
            if (webJarResourcePath != null)
                return chain.resolveResource(exchange, webJarResourcePath, locations);
        }
        return resolved;
    }

    @Override
    public Mono<String> resolveUrlPath(String resourcePath, List<? extends Resource> locations, ResourceResolverChain chain) {
        Mono<String> path = chain.resolveUrlPath(resourcePath, locations);
        if (!Mono.empty().equals(path)) {
            String webJarResourcePath = findResourcePath(resourcePath);
            if (webJarResourcePath != null)
                return chain.resolveUrlPath(webJarResourcePath, locations);
        }
        return path;
    }

    private String findResourcePath(String path) {
        if (!OpenApiConstant.KNIFE4J_INDEX_PAGE.equals(path)) {
            return null;
        }
        return path;
    }
}
