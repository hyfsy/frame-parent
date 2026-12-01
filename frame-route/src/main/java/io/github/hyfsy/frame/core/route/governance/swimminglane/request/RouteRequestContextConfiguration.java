
package io.github.hyfsy.frame.core.route.governance.swimminglane.request;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import feign.Client;

@Configuration
public class RouteRequestContextConfiguration {

    @Configuration
    @ConditionalOnClass(Client.class)
    public static class FeignRouteRequestContextConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public FeignRouteRequestContextSetter feignRouteRequestSetter() {
            return new FeignRouteRequestContextSetter();
        }
    }

    @Configuration
    @ConditionalOnClass({WebClient.class, WebClientCustomizer.class})
    public static class WebClientRouteRequestContextConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebClientRouteRequestContextSetter webClientRouteRequestContextSetter() {
            return new WebClientRouteRequestContextSetter();
        }
    }

    @Configuration
    @ConditionalOnClass(RestTemplate.class)
    public static class RestTemplateRouteRequestContextConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public RestTemplateRouteRequestContextSetter restTemplateRouteRequestContextSetter() {
            return new RestTemplateRouteRequestContextSetter();
        }
    }
}
