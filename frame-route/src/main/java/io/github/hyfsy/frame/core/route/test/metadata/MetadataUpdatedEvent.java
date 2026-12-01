
package io.github.hyfsy.frame.core.route.test.metadata;

import org.springframework.context.ApplicationEvent;

public class MetadataUpdatedEvent extends ApplicationEvent {
    public MetadataUpdatedEvent(Object source) {
        super(source);
    }
}
