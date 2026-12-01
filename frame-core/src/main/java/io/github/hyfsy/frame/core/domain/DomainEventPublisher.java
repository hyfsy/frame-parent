
package io.github.hyfsy.frame.core.domain;

/**
 * @deprecated {@link io.github.hyfsy.frame.api.domain.DomainEventPublisher}
 */
@Deprecated
public interface DomainEventPublisher {
    void publishEvent(Object event);
}
