package io.github.hyfsy.frame.core.route.config;

import io.github.hyfsy.frame.core.route.web.reactor.socket.WebFluxWebSocketRequestContextLookupStrategy;
import io.github.hyfsy.frame.core.route.web.reactor.socket.WebSocketRouteContextWebFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(value = {org.springframework.web.reactive.socket.WebSocketHandler.class,
        io.github.hyfsy.frame.websocket.api.reactor.ServiceWebSocketSession.class})
class WebContextConfiguration$WebFluxWebSocketContextConfiguration {
    @Bean
    @ConditionalOnMissingBean
    public WebFluxWebSocketRequestContextLookupStrategy webFluxWebSocketRequestContextLookupStrategy() {
        return new WebFluxWebSocketRequestContextLookupStrategy();
    }

    @Bean
    @ConditionalOnMissingBean
    public WebSocketRouteContextWebFilter webSocketRouteContextWebFilter() {
        return new WebSocketRouteContextWebFilter();
    }
}
