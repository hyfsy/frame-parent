
package io.github.hyfsy.frame.examples.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        return builder.routes() //
            .route("demo_service", r -> r.path("/send/**").uri("lb://demo-service")) //
            .route("demo_service_ws", r -> r.path("/api/v4/ws/**").uri("lb:ws://demo-service")) //
            .route("all_match", r -> r.path("/**").uri("http://localhost:8080")) //
            .build();
    }

    // @Bean
    // public LosslessEventDebugListener losslessEventDebugListener() {
    // return new LosslessEventDebugListener();
    // }
}
