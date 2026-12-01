
package io.github.hyfsy.frame.core.route.test.metadata;

import org.springframework.context.ApplicationEvent;

public class AnnotationUpdatedEvent extends ApplicationEvent {

    public AnnotationUpdatedEvent(Object source) {
        super(source);
    }
}
