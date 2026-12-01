package io.github.hyfsy.frame.core.route.swimminglane.request;

import io.github.hyfsy.frame.websocket.api.discovery.WebSocketServiceDiscoveryInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// TODO gateway部分功能以后要拆为client的功能，这边先这样写
@Configuration
@ConditionalOnClass(WebSocketServiceDiscoveryInterceptor.class)
public class RouteRequestContextConfiguration$WebSocketRouteRequestContextConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public WebSocketRouteRequestContextSetter webSocketRouteRequestContextSetter() {
        return new WebSocketRouteRequestContextSetter();
    }
}
