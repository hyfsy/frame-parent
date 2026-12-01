
package io.github.hyfsy.frame.core.route.governance.lossless.delay;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;

import io.github.hyfsy.frame.core.route.spring.condition.ConditionalOnSpringCloudFramework;

@Configuration
public class LosslessDelayConfiguration {

    @Deprecated
    // @Configuration
    public static class LosslessSyncDelayConfiguration {

        // @Bean
        @ConditionalOnMissingBean
        public LosslessDelayService losslessDelayService() {
            return new LosslessDelayService();
        }

    }

    @Configuration
    @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
    @ConditionalOnSpringCloudFramework
    public static class LosslessAsyncDelayConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LosslessAsyncDelayService losslessAsyncDelayService() {
            return new LosslessAsyncDelayService();
        }

        @Role(BeanDefinition.ROLE_INFRASTRUCTURE)
        @Bean
        @ConditionalOnMissingBean
        public AutoServiceRegistrationDelayAdvisor autoServiceRegistrationDelayAdvisor() {
            return new AutoServiceRegistrationDelayAdvisor();
        }

        @Bean
        @ConditionalOnMissingBean
        public AutoServiceRegistrationEagerInitializeChecker autoServiceRegistrationEagerInitializeChecker() {
            return new AutoServiceRegistrationEagerInitializeChecker();
        }
    }
}
