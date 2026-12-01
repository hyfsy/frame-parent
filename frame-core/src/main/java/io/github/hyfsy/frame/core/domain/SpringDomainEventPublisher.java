
package io.github.hyfsy.frame.core.domain;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.ApplicationEventPublisherAware;

import io.github.hyfsy.frame.api.domain.DomainEventPublisher;

public class SpringDomainEventPublisher implements DomainEventPublisher,
        io.github.hyfsy.frame.core.domain.DomainEventPublisher, ApplicationEventPublisherAware {

    private ApplicationEventPublisher applicationEventPublisher;

    @Override
    public void setApplicationEventPublisher(ApplicationEventPublisher applicationEventPublisher) {
        this.applicationEventPublisher = applicationEventPublisher;
    }

    @Override
    public void publishEvent(Object event) {
        this.applicationEventPublisher.publishEvent(event);
    }
}
