
package io.github.hyfsy.frame.api.domain;

public interface DomainEventPublisher {
    void publishEvent(Object event);
}
