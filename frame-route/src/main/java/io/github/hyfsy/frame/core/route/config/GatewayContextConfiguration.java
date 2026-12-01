
package io.github.hyfsy.frame.core.route.config;

import io.github.hyfsy.frame.core.route.gateway.RouteHttpHeadersFilter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnClass(GlobalFilter.class)
public class GatewayContextConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RouteHttpHeadersFilter routeHttpHeadersFilter() {
        return new RouteHttpHeadersFilter();
    }
}
