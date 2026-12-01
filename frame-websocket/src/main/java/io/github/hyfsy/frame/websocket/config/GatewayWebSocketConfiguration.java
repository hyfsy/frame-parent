
package io.github.hyfsy.frame.websocket.config;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.Ordered;
import org.springframework.web.reactive.HandlerMapping;
import org.springframework.web.reactive.handler.SimpleUrlHandlerMapping;
import org.springframework.web.reactive.socket.WebSocketHandler;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscovery;
import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryInterceptor;
import io.github.hyfsy.frame.websocket.gateway.*;
import io.github.hyfsy.frame.websocket.interceptor.ServiceNameMapping;
import io.github.hyfsy.frame.websocket.interceptor.ServiceNameMappingsGatewayWebSocketMessageInterceptor;

import reactor.netty.http.client.HttpClient;

/**
 * 提供一个token给前端，连接时前端传递过来，并删除token，防范csrf攻击；校验origin，防范连接劫持
 */
@Configuration
@ConditionalOnClass(value = {WebSocketHandler.class, GlobalFilter.class})
@ConditionalOnProperty(name = {FrameConstants.PROPERTY_PREFIX + ".websocket.enabled",
    FrameConstants.PROPERTY_PREFIX + ".websocket.gateway.enabled"}, matchIfMissing = true, havingValue = "true")
public class GatewayWebSocketConfiguration {

    @Autowired
    private WebSocketProperties properties;

    @Bean("gatewayWebSocketHandlerMapping")
    @ConditionalOnMissingBean(name = "gatewayWebSocketHandlerMapping")
    public HandlerMapping
        gatewayWebSocketHandlerMapping(GatewayWebSocketMessagingHandler gatewayWebSocketMessagingHandler) {

        if (properties.isEnabled() && properties.getApiPath().equals(properties.getGateway().getApiPath())) {
            throw new IllegalArgumentException(
                "Property value [" + FrameConstants.PROPERTY_PREFIX + ".websocket.api-path] can't same as ["
                    + FrameConstants.PROPERTY_PREFIX + ".websocket.gateway.api-path]");
        }

        Map<String, WebSocketHandler> map = new HashMap<>(1);
        map.put(properties.getGateway().getApiPath(), gatewayWebSocketMessagingHandler);

        final SimpleUrlHandlerMapping mapping = new SimpleUrlHandlerMapping();
        mapping.setOrder(Ordered.HIGHEST_PRECEDENCE);
        mapping.setUrlMap(map);
        return mapping;
    }

    @Bean
    @ConditionalOnMissingBean
    public GatewayWebSocketMessagingHandler gatewayWebSocketMessagingHandler() {
        return new GatewayWebSocketMessagingHandler();
    }

    @Bean
    @ConditionalOnMissingBean
    public GatewayWebFluxWebSocketHandlerBridge gatewayWebFluxWebSocketHandlerBridge() {
        return new GatewayWebFluxWebSocketHandlerBridge();
    }

    @Bean
    @ConditionalOnMissingBean
    public WebSocketServiceDiscovery webSocketServiceDiscovery() {
        return new DefaultWebSocketServiceDiscovery();
    }

    @Bean
    @ConditionalOnMissingBean
    public DefaultWebSocketServiceDiscoveryClient defaultWebSocketServiceDiscoveryClient(
        WebSocketServiceDiscovery webSocketServiceDiscovery,
        @Autowired(required = false) List<WebSocketServiceDiscoveryInterceptor> webSocketServiceDiscoveryInterceptors) {
        return new DefaultWebSocketServiceDiscoveryClient(webSocketServiceDiscovery,
            webSocketServiceDiscoveryInterceptors);
    }

    // @Bean
    // public GatewayWebSocketMessageInterceptors gatewayWebSocketMessageInterceptors(
    // @Autowired(required = false) List<GatewayWebSocketMessageInterceptor> gatewayWebSocketMessageInterceptors,
    // WebSocketMessageInterceptors webSocketMessageInterceptors) {
    // return new GatewayWebSocketMessageInterceptors(gatewayWebSocketMessageInterceptors,
    // webSocketMessageInterceptors);
    // }

    @Bean
    @ConditionalOnMissingBean
    public ServiceNameMapping serviceNameMapping() {
        return new ServiceNameMapping();
    }

    @Bean
    @ConditionalOnMissingBean
    public ServiceNameMappingsGatewayWebSocketMessageInterceptor
        serviceNameMappingsGatewayWebSocketMessageInterceptor(ServiceNameMapping serviceNameMapping) {
        return new ServiceNameMappingsGatewayWebSocketMessageInterceptor(serviceNameMapping);
    }

    @Configuration
    @ConditionalOnClass({WebSocketHandler.class, HttpClient.class})
    protected static class NettyHttpClientConfiguration {

        @Bean
        @Primary
        public ExtensionSupportReactorNettyWebSocketClient
            extensionSupportReactorNettyWebSocketClient(HttpClient httpClient) {
            return new ExtensionSupportReactorNettyWebSocketClient(httpClient);
        }
    }

}
