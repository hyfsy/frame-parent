
package io.github.hyfsy.frame.core.route.governance.lossless.grace;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.socket.WebFluxWebSocketGraceShutdown;
import io.github.hyfsy.frame.core.route.governance.lossless.grace.socket.WebMvcWebSocketGraceShutdown;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;

@Configuration
@ConditionalOnClass(WebSocketMessageInterceptor.class)
public class LosslessGraceShutdownConfiguration$WebSocketLosslessGraceShutdownConfiguration {

    @Configuration
    @ConditionalOnClass(value = {WebSocketMessageInterceptor.class, WebSocketHandler.class})
    public static class WebMvcWebSocketRouteConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebMvcWebSocketGraceShutdown webMvcWebSocketGraceShutdown() {
            return new WebMvcWebSocketGraceShutdown();
        }
    }

    @Configuration
    @ConditionalOnClass(
        value = {WebSocketMessageInterceptor.class, org.springframework.web.reactive.socket.WebSocketHandler.class})
    public static class WebFluxWebSocketRouteConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebFluxWebSocketGraceShutdown webFluxWebSocketGraceShutdown() {
            return new WebFluxWebSocketGraceShutdown();
        }
    }
}
