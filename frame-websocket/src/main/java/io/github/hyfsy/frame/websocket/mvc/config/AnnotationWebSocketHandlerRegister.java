
package io.github.hyfsy.frame.websocket.mvc.config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.util.CollectionUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketFilter;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketHandlerDecorator;
import io.github.hyfsy.frame.websocket.config.AbstractWebSocketHandlerMethodMapping;
import io.github.hyfsy.frame.websocket.config.WebSocketProperties;
import io.github.hyfsy.frame.websocket.mvc.interceptor.ServiceWebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.mvc.AnnotationWebSocketHandler;

public class AnnotationWebSocketHandlerRegister extends AbstractWebSocketHandlerMethodMapping {

    private final WebSocketProperties webSocketProperties;
    private final WebSocketMessageCodec<WebSocketMessage<?>> codec;
    private final List<WebSocketFilter> webSocketFilters;
    private final ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors;
    private final List<WebSocketHandlerDecorator> webSocketHandlerDecorators;

    public AnnotationWebSocketHandlerRegister(WebSocketProperties webSocketProperties,
        WebSocketMessageCodec<WebSocketMessage<?>> codec, List<WebSocketFilter> webSocketFilters,
        ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors,
        List<WebSocketHandlerDecorator> webSocketHandlerDecorators) {
        this.webSocketProperties = webSocketProperties;
        this.codec = codec;
        this.webSocketFilters = webSocketFilters == null ? new ArrayList<>() : webSocketFilters;
        this.serviceWebSocketMessageInterceptors = serviceWebSocketMessageInterceptors;
        this.webSocketHandlerDecorators =
            webSocketHandlerDecorators == null ? new ArrayList<>() : webSocketHandlerDecorators;
    }

    private void registerV2(WebSocketHandlerRegistry registry) {
        Map<WebSocketMappingInfo, HandlerMethod> mappings = getMappings();
        Map<String, HandlerMethod> endpointMappings = new HashMap<>();

        for (Map.Entry<WebSocketMappingInfo, HandlerMethod> entry : mappings.entrySet()) {
            for (String endpoint : entry.getKey().getEndpoints()) {
                endpointMappings.put(endpoint, entry.getValue());
            }
        }

        String[] allowOrigins = webSocketProperties.getAllowOrigins();
        allowOrigins = allowOrigins == null || allowOrigins.length == 0 ? new String[] {"*"} : allowOrigins;
        WebSocketHandler webSocketHandler =
            new AnnotationWebSocketHandler(endpointMappings, webSocketProperties.getSupportedSubProtocols(), codec,
                webSocketFilters, serviceWebSocketMessageInterceptors);
        webSocketHandler = decorate(webSocketHandler);
        registry.addHandler(webSocketHandler, webSocketProperties.getApiPath())
            // TODO
            // .addInterceptors(new ServletHandshakeInterceptor())
            .setAllowedOrigins(allowOrigins);
    }

    private WebSocketHandler decorate(WebSocketHandler webSocketHandler) {
        if (!CollectionUtils.isEmpty(webSocketHandlerDecorators)) {
            for (WebSocketHandlerDecorator webSocketHandlerDecorator : webSocketHandlerDecorators) {
                webSocketHandler = webSocketHandlerDecorator.decorate(webSocketHandler);
            }
        }
        return webSocketHandler;
    }

    public void register(WebSocketHandlerRegistry registry) {
        // registerV1(registry);
        registerV2(registry);
    }

    // public void registerV1(WebSocketHandlerRegistry registry) {
    // Map<WebSocketMappingInfo, HandlerMethod> mappings = mappingRegistry.getMappings();
    // for (Map.Entry<WebSocketMappingInfo, HandlerMethod> entry : mappings.entrySet()) {
    // WebSocketMappingInfo webSocketMappingInfo = entry.getKey();
    // HandlerMethod handlerMethod = entry.getValue();
    // List<String> paths = new ArrayList<>();
    // for (String endpoint : webSocketMappingInfo.endpoints) {
    // paths.add(webSocketProperties.getApiPath() + (endpoint.startsWith("/") ? endpoint : "/" + endpoint));
    // }
    // CorsConfiguration corsConfiguration = mappingRegistry.getCorsConfiguration(handlerMethod);
    // List<String> allowedOrigins = null;
    // if (corsConfiguration != null) {
    // allowedOrigins = corsConfiguration.getAllowedOrigins();
    // }
    // registry
    // .addHandler(new AnnotationWebSocketHandler(handlerMethod,
    // webSocketProperties.getSupportedSubProtocols(), codec), paths.toArray(new String[0]))
    // // TODO
    // // .addInterceptors(new ServletHandshakeInterceptor())
    // .setAllowedOrigins(CollectionUtils.isEmpty(allowedOrigins) ? new String[]{"*"} : allowedOrigins.toArray(new
    // String[0]));
    // }
    // }

}
