
package io.github.hyfsy.frame.core.route.governance.message;

import org.springframework.context.ApplicationEvent;

public class MessageGrayConfigChangedEvent extends ApplicationEvent {

    private final MessageGrayConfig messageGrayConfig;

    public MessageGrayConfigChangedEvent(Object source, MessageGrayConfig messageGrayConfig) {
        super(source);
        this.messageGrayConfig = messageGrayConfig;
    }

    public MessageGrayConfig getMessageGrayConfig() {
        return messageGrayConfig;
    }
}
