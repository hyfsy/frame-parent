
package io.github.hyfsy.frame.core.route.config;

import io.github.hyfsy.frame.core.route.web.mvc.socket.WebMvcWebSocketRequestContextLookupStrategy;
import io.github.hyfsy.frame.core.route.web.mvc.socket.WebSocketRouteContextFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;

import io.github.hyfsy.frame.websocket.api.mvc.ServiceWebSocketSession;

@Configuration
@ConditionalOnClass(value = {WebSocketHandler.class, ServiceWebSocketSession.class})
class WebContextConfiguration$WebMvcWebSocketContextConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public WebMvcWebSocketRequestContextLookupStrategy webMvcWebSocketRequestContextLookupStrategy() {
        return new WebMvcWebSocketRequestContextLookupStrategy();
    }

    @Bean
    @ConditionalOnMissingBean
    public WebSocketRouteContextFilter webSocketRouteContextFilter() {
        return new WebSocketRouteContextFilter();
    }
}
