
package io.github.hyfsy.frame.core.route.test.metadata;

import org.springframework.context.ApplicationEvent;

public class LabelUpdatedEvent extends ApplicationEvent {

    public LabelUpdatedEvent(Object source) {
        super(source);
    }
}
