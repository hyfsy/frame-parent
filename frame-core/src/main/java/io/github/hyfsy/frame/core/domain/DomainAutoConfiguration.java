

package io.github.hyfsy.frame.core.domain;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.common.constant.FrameConstants;

import io.github.hyfsy.frame.api.domain.DomainEventPublisher;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Configuration
@ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "api.domain.enabled", matchIfMissing = true)
@EnableDomainEntity
public class DomainAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public DomainApplicationContextHelper domainApplicationContextHelper() {
        return new DomainApplicationContextHelper();
    }

    @Bean
    @ConditionalOnMissingBean(DomainEventPublisher.class)
    public SpringDomainEventPublisher springDomainEventPublisher() {
        return new SpringDomainEventPublisher();
    }

    /**
     * @deprecated 兼容以前的接口
     */
    @Deprecated
    @Bean
    @ConditionalOnMissingBean(DomainEventPublisher.class)
    public SpringDomainEventPublisher springDomainEventPublisherDeprecated() {
        return new SpringDomainEventPublisher();
    }

    // @Bean
    // @ConditionalOnMissingBean(IntegrationEventPublisher.class)
    // public NoopIntegrationEventPublisher noopIntegrationEventPublisher() {
    // return new NoopIntegrationEventPublisher();
    // }
}
