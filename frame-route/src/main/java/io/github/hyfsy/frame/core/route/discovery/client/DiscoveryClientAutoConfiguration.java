
package io.github.hyfsy.frame.core.route.discovery.client;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@ConditionalOnClass(DiscoveryClient.class)
public class DiscoveryClientAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RouteServiceInstanceFilter routeServiceInstanceFilter() {
        return new RouteServiceInstanceFilter();
    }

    @Bean
    @ConditionalOnMissingBean
    public RouteDiscoveryClientInterceptor routeDiscoveryClientInterceptor() {
        return new RouteDiscoveryClientInterceptor();
    }
}
