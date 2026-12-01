
package io.github.hyfsy.frame.core.domain;

import io.github.hyfsy.frame.api.domain.IntegrationEventPublisher;

public class NoopIntegrationEventPublisher implements IntegrationEventPublisher {
    @Override
    public void publishEvent(Object event) {

    }
}
