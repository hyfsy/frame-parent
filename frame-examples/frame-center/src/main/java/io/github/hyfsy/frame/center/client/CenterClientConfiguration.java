
package io.github.hyfsy.frame.center.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * @author hyf
 * @since 1.0.0
 */
@Configuration
public class CenterClientConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @Bean
    @ConditionalOnMissingBean
    public CenterClient centerClient(@Value("${spring.application.name}") String serviceId, RestTemplate restTemplate) {
        return new CenterClient(serviceId, restTemplate);
    }

    @Bean
    @ConditionalOnMissingBean
    public CenterRequestFilter centerRequestFilter() {
        return new CenterRequestFilter();
    }
}
