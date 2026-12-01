
package io.github.hyfsy.frame.core.route.config;

import io.github.hyfsy.frame.core.route.web.socket.WebSocketTransmissionInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;

@Configuration
@ConditionalOnClass(WebSocketMessageInterceptor.class)
class TransmissionConfiguration$WebSocketTransmissionConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public WebSocketTransmissionInterceptor webSocketTransmissionInterceptor() {
        return new WebSocketTransmissionInterceptor();
    }
}
