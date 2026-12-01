
package io.github.hyfsy.frame.websocket.config;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;
import org.springframework.web.reactive.socket.WebSocketMessage;
import org.springframework.web.reactive.socket.server.support.WebSocketHandlerAdapter;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketHandlerDecorator;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebFilter;
import io.github.hyfsy.frame.websocket.interceptor.WebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.reactor.interceptor.ServiceWebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.reactor.WebFluxSocketMessageCodec;
import io.github.hyfsy.frame.websocket.reactor.config.AnnotationWebSocketHandlerRegister;
import io.github.hyfsy.frame.websocket.reactor.config.InterceptedHandshakeWebSocketService;

/**
 * 提供一个token给前端，连接时前端传递过来，并删除token，防范csrf攻击；校验origin，防范连接劫持
 */
@Configuration
@ConditionalOnClass(WebSocketHandler.class)
@ConditionalOnProperty(name = FrameConstants.PROPERTY_PREFIX + ".websocket.enabled", matchIfMissing = true,
    havingValue = "true")
public class WebFluxWebSocketConfiguration {

    @Autowired
    private WebSocketProperties properties;

    @Bean
    @ConditionalOnMissingBean
    public AnnotationWebSocketHandlerRegister annotationWebSocketHandlerRegister(WebSocketProperties properties,
        WebSocketMessageCodec<WebSocketMessage> codec,
        @Autowired(required = false) List<WebSocketWebFilter> webSocketWebFilters,
        ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors,
        @Autowired(required = false) List<WebSocketHandlerDecorator> webSocketHandlerDecorators) {
        return new AnnotationWebSocketHandlerRegister(properties, codec, webSocketWebFilters,
            serviceWebSocketMessageInterceptors, webSocketHandlerDecorators);
    }

    @Bean("webfluxWebSocketHandlerMapping")
    @ConditionalOnMissingBean(name = "webfluxWebSocketHandlerMapping")
    public SimpleUrlHandlerMapping
        webfluxWebSocketHandlerMapping(AnnotationWebSocketHandlerRegister annotationWebSocketHandlerRegister) {

        Map<String, WebSocketHandler> map = new HashMap<>(1);
        annotationWebSocketHandlerRegister.register(map);

        final SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
        mapping.setOrder(Ordered.HIGHEST_PRECEDENCE);
        mapping.setUrlMap(map);
        return mapping;
    }

    @Bean
    @ConditionalOnMissingBean
    public WebSocketHandlerAdapter webSocketHandlerAdapter() {
        InterceptedHandshakeWebSocketService handshakeWebSocketService = new InterceptedHandshakeWebSocketService();
        handshakeWebSocketService.setAllowedOrigins(Arrays.asList(properties.getAllowOrigins()));
        return new WebSocketHandlerAdapter(handshakeWebSocketService);
    }

    @Bean
    @ConditionalOnMissingBean
    public WebFluxSocketMessageCodec webfluxWsMessageCodec() {
        return new WebFluxSocketMessageCodec();
    }

    @Bean
    @ConditionalOnMissingBean
    public ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors(
        @Autowired(required = false) List<ServiceWebSocketMessageInterceptor> serviceWebSocketMessageInterceptors,
        WebSocketMessageInterceptors webSocketMessageInterceptors) {
        return new ServiceWebSocketMessageInterceptors(serviceWebSocketMessageInterceptors,
            webSocketMessageInterceptors);
    }

}
