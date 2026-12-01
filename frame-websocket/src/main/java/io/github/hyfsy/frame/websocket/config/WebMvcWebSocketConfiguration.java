
package io.github.hyfsy.frame.websocket.config;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.config.annotation.EnableWebSocket;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageCodec;
import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketFilter;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketHandlerDecorator;
import io.github.hyfsy.frame.websocket.interceptor.WebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.mvc.interceptor.ServiceWebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.mvc.WebMvcSocketMessageCodec;
import io.github.hyfsy.frame.websocket.mvc.config.AnnotationWebSocketConfigurer;
import io.github.hyfsy.frame.websocket.mvc.config.AnnotationWebSocketHandlerRegister;

/**
 * 提供一个token给前端，连接时前端传递过来，并删除token，防范csrf攻击；校验origin，防范连接劫持
 */
@Configuration
@ConditionalOnClass(WebSocketHandler.class)
@ConditionalOnProperty(name = FrameConstants.PROPERTY_PREFIX + ".websocket.enabled", matchIfMissing = true,
    havingValue = "true")
@EnableWebSocket
public class WebMvcWebSocketConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AnnotationWebSocketHandlerRegister annotationWebSocketHandlerRegister(WebSocketProperties properties,
        WebSocketMessageCodec<WebSocketMessage<?>> codec,
        @Autowired(required = false) List<WebSocketFilter> webSocketFilters,
        ServiceWebSocketMessageInterceptors serviceWebSocketMessageInterceptors,
        @Autowired(required = false) List<WebSocketHandlerDecorator> webSocketHandlerDecorators) {
        return new AnnotationWebSocketHandlerRegister(properties, codec, webSocketFilters,
            serviceWebSocketMessageInterceptors, webSocketHandlerDecorators);
    }

    @Bean
    @ConditionalOnMissingBean
    public AnnotationWebSocketConfigurer annotationWebSocketConfigurer(AnnotationWebSocketHandlerRegister register) {
        return new AnnotationWebSocketConfigurer(register);
    }

    @Bean
    @ConditionalOnMissingBean
    public WebMvcSocketMessageCodec webMvcSocketMessageCodec() {
        return new WebMvcSocketMessageCodec();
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
