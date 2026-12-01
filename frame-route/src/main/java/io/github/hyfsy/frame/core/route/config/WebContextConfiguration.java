
package io.github.hyfsy.frame.core.route.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.DelegatingWebFluxConfiguration;
import org.springframework.web.servlet.config.annotation.DelegatingWebMvcConfiguration;

import io.github.hyfsy.frame.core.route.web.DynamicRequestContextProvider;
import io.github.hyfsy.frame.core.route.web.mvc.CachedRequestFilter;
import io.github.hyfsy.frame.core.route.web.mvc.RouteContextFilter;
import io.github.hyfsy.frame.core.route.web.mvc.WebMvcRequestContextLookupStrategy;
import io.github.hyfsy.frame.core.route.web.reactor.RouteContextWebFilter;
import io.github.hyfsy.frame.core.route.web.reactor.WebFluxRequestContextLookupStrategy;

@Configuration
public class WebContextConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DynamicRequestContextProvider dynamicRequestContextProvider() {
        return new DynamicRequestContextProvider();
    }

    @Configuration
    @ConditionalOnClass(DelegatingWebMvcConfiguration.class)
    static class WebMvcContextConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public WebMvcRequestContextLookupStrategy webMvcRequestContextLookupStrategy() {
            return new WebMvcRequestContextLookupStrategy();
        }

        @Bean
        @ConditionalOnMissingBean
        public RouteContextFilter routeContextFilter() {
            return new RouteContextFilter();
        }

        @Bean
        @ConditionalOnMissingBean
        public CachedRequestFilter cachedRequestFilter() {
            return new CachedRequestFilter();
        }
    }

    @Configuration
    @ConditionalOnClass(DelegatingWebFluxConfiguration.class)
    static class WebFluxContextConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public WebFluxRequestContextLookupStrategy webFluxRequestContextLookupStrategy() {
            return new WebFluxRequestContextLookupStrategy();
        }

        @Bean
        @ConditionalOnMissingBean
        public RouteContextWebFilter routeContextWebFilter() {
            return new RouteContextWebFilter();
        }
    }

    // TODO WS Configuration

}
