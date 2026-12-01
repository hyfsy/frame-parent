

package io.github.hyfsy.frame.core.route.discovery.metadata;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import io.github.hyfsy.frame.core.route.discovery.git.GitDiscoveryAutoConfiguration;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
@Import(GitDiscoveryAutoConfiguration.class)
public class DiscoveryMetadataAutoConfiguration {

    @Order(Ordered.HIGHEST_PRECEDENCE + 100)
    @Bean
    @ConditionalOnMissingBean
    public SystemDiscoveryMetadataAware systemDiscoveryMetadataAware() {
        return new SystemDiscoveryMetadataAware();
    }

    @Order(Ordered.HIGHEST_PRECEDENCE + 200)
    @Bean
    @ConditionalOnMissingBean
    public DefaultDiscoveryMetadataAware defaultDiscoveryMetadataAware() {
        return new DefaultDiscoveryMetadataAware();
    }

    @Bean
    @ConditionalOnMissingBean
    public DiscoveryMetadataInitializer discoveryMetadataInitializer() {
        return new DefaultDiscoveryMetadataInitializer();
    }

    @Bean
    @ConditionalOnMissingBean
    public ServiceMetadata serviceMetadata(DiscoveryMetadataInitializer discoveryMetadataInitializer) {
        DefaultServiceMetadata serviceMetadata = new DefaultServiceMetadata();
        discoveryMetadataInitializer.initiateMetadataMap().forEach(serviceMetadata::putMetadata);
        return serviceMetadata;
    }

    @Configuration
    @ConditionalOnClass(Registration.class)
    public static class RegistrationDiscoveryMetadataConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public DiscoveryMetadataInitializer discoveryMetadataInitializer(
            @Autowired(required = false) Registration registration,
            @Autowired(required = false) AbstractAutoServiceRegistration<Registration> autoServiceRegistration) {
            return new RegistrationDiscoveryMetadataInitializer(registration, autoServiceRegistration);
        }

        @Bean
        @ConditionalOnMissingBean
        public ServiceMetadata serviceMetadata(DiscoveryMetadataInitializer discoveryMetadataInitializer,
            @Autowired(required = false) Registration registration) {
            RegistrationServiceMetadata serviceMetadata = new RegistrationServiceMetadata(registration);
            discoveryMetadataInitializer.initiateMetadataMap().forEach(serviceMetadata::putMetadata);
            return serviceMetadata;
        }
    }
}
