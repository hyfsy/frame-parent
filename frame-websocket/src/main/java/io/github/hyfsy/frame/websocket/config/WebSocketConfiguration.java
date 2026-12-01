
package io.github.hyfsy.frame.websocket.config;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.websocket.interceptor.WebSocketMessageInterceptors;
import io.github.hyfsy.frame.websocket.interceptor.LoggingWebSocketMessageInterceptor;
import io.github.hyfsy.frame.websocket.interceptor.ShapingWebSocketMessageInterceptor;

import java.util.List;

@Configuration
@EnableConfigurationProperties(WebSocketProperties.class)
@ConditionalOnProperty(name = FrameConstants.PROPERTY_PREFIX + ".websocket.enabled", matchIfMissing = true,
    havingValue = "true")
public class WebSocketConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LoggingWebSocketMessageInterceptor loggingWebSocketMessageInterceptor() {
        return new LoggingWebSocketMessageInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean
    public ShapingWebSocketMessageInterceptor shapingWebSocketMessageInterceptor() {
        return new ShapingWebSocketMessageInterceptor();
    }

    @Bean
    @ConditionalOnMissingBean
    public WebSocketMessageInterceptors webSocketMessageInterceptors(
        @Autowired(required = false) List<WebSocketMessageInterceptor> messageInterceptors) {
        return new WebSocketMessageInterceptors(messageInterceptors);
    }

}
