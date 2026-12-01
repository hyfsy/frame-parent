package io.github.hyfsy.frame.core.route.governance.lossless.notice;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor.LosslessNoticeWebFluxSocketInterceptor;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor.LosslessNoticeWebMvcSocketInterceptor;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.filter.LosslessNoticeWebSocketFilter;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.filter.LosslessNoticeWebSocketWebFilter;
import io.github.hyfsy.frame.websocket.api.WebSocketMessageInterceptor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.WebSocketHandler;

@Configuration
@ConditionalOnClass(WebSocketMessageInterceptor.class)
public class LosslessNoticeConfiguration$WebSocketLosslessNoticeConfiguration {

    @ConditionalOnClass(value = WebSocketHandler.class)
    public static class WebMvcWebSocketLosslessNoticeConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeWebSocketFilter losslessNoticeWebSocketFilter() {
            return new LosslessNoticeWebSocketFilter();
        }

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeWebMvcSocketInterceptor losslessNoticeWebMvcSocketInterceptor() {
            return new LosslessNoticeWebMvcSocketInterceptor();
        }
    }

    @ConditionalOnClass(value = org.springframework.web.reactive.socket.WebSocketHandler.class)
    public static class WebFluxWebSocketLosslessNoticeConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeWebSocketWebFilter losslessNoticeWebSocketWebFilter() {
            return new LosslessNoticeWebSocketWebFilter();
        }

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeWebFluxSocketInterceptor losslessNoticeWebFluxSocketInterceptor() {
            return new LosslessNoticeWebFluxSocketInterceptor();
        }
    }
}
