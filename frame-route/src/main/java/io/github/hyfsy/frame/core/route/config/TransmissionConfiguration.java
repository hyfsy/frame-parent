
package io.github.hyfsy.frame.core.route.config;

import io.github.hyfsy.frame.core.route.TransmissionProviderManager;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

import io.github.hyfsy.frame.core.route.web.feign.FeignTransmissionInterceptor;
import io.github.hyfsy.frame.core.route.web.mvc.RestTemplateBeanPostProcessor;
import io.github.hyfsy.frame.core.route.web.mvc.RestTemplateTransmissionInterceptor;
import io.github.hyfsy.frame.core.route.web.reactor.WebClientBeanPostProcessor;
import io.github.hyfsy.frame.core.route.web.reactor.WebClientTransmissionInterceptor;

import feign.Client;

@Configuration
public class TransmissionConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public TransmissionProviderManager transmissionProviderManager() {
        return new TransmissionProviderManager();
    }

    @Configuration
    @ConditionalOnClass(Client.class)
    static class FeignTransmissionConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public FeignTransmissionInterceptor feignTransmissionInterceptor() {
            return new FeignTransmissionInterceptor();
        }
    }

    @Configuration
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    @ConditionalOnClass(RestTemplate.class)
    static class RestTemplateTransmissionConfiguration {

        @Bean
        public RestTemplateBeanPostProcessor restTemplateBeanPostProcessor() {
            return new RestTemplateBeanPostProcessor();
        }

        @Bean
        @ConditionalOnMissingBean
        public RestTemplateTransmissionInterceptor restTemplateTransmissionInterceptor() {
            return new RestTemplateTransmissionInterceptor();
        }
    }

    @Configuration
    @ConditionalOnClass(WebClient.class)
    static class WebClientTransmissionConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebClientBeanPostProcessor webClientBeanPostProcessor() {
            return new WebClientBeanPostProcessor();
        }

        @Bean
        @ConditionalOnMissingBean
        public WebClientTransmissionInterceptor webClientTransmissionInterceptor() {
            return new WebClientTransmissionInterceptor();
        }
    }

    // TODO WS Configuration

}
