
package io.github.hyfsy.frame.core.route.governance.message.rabbitmq;

import io.github.hyfsy.frame.message.MessageException;

public class RouteMessageRequeueException extends MessageException {

    public RouteMessageRequeueException(String message) {
        super(message);
    }

    public RouteMessageRequeueException(String message, Throwable cause) {
        super(message, cause);
    }
}
