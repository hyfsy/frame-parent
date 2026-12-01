
package io.github.hyfsy.frame.core.route.shadow.baffle;

import io.github.hyfsy.frame.common.enhance.Enhance;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.shadow.baffle.feign.FeignBaffleBeanPostProcessor;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.shadow.baffle.webflux.WebClientEnhanceBehavior;
import io.github.hyfsy.frame.core.route.shadow.baffle.webflux.WebClientEnhancer;
import io.github.hyfsy.frame.core.route.shadow.baffle.webmvc.RestTemplateEnhancer;
import feign.Feign;
import org.springframework.beans.factory.support.RootBeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.reactive.function.client.WebClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class BaffleConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public BaffleConfigsProxy baffleConfigsProxy(@SpringApplicationName String appName,
                                                 GovernanceConfigRepository governanceConfigRepository) {
        return new BaffleConfigsProxy(appName, governanceConfigRepository);
    }

    @Configuration
    @ConditionalOnClass(Feign.class)
    @Role(RootBeanDefinition.ROLE_INFRASTRUCTURE)
    static class FeignBaffleConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public FeignBaffleBeanPostProcessor feignBaffleBeanPostProcessor() {
            return new FeignBaffleBeanPostProcessor();
        }

    }

    @Configuration
    @ConditionalOnClass(RestTemplate.class)
    static class WebMvcBaffleConfiguration {

        // @Bean
        // @ConditionalOnMissingBean
        // public HttpAccessorEnhanceBehavior httpAccessorEnhanceBehavior(BaffleConfigs baffleConfigs) {
        //     return new HttpAccessorEnhanceBehavior(baffleConfigs);
        // }

        @Bean
        public Enhance RestTemplateEnhance(BaffleConfigs baffleConfigs) {
            return RestTemplateEnhancer.getEnhance(baffleConfigs);
        }
    }

    @Configuration
    @ConditionalOnClass({WebClient.class, WebClientCustomizer.class})
    static class WebFluxBaffleConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public WebClientEnhanceBehavior webClientEnhanceBehavior(BaffleConfigs baffleConfigs) {
            return new WebClientEnhanceBehavior(baffleConfigs);
        }

        @Bean
        public Enhance WebClientEnhance(WebClientEnhanceBehavior webClientEnhanceBehavior) {
            return WebClientEnhancer.getEnhance(webClientEnhanceBehavior);
        }
    }
}
