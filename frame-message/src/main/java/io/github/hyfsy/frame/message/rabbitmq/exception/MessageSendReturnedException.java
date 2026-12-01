
package io.github.hyfsy.frame.message.rabbitmq.exception;

import io.github.hyfsy.frame.message.Message;
import io.github.hyfsy.frame.message.MessageSendException;

public class MessageSendReturnedException extends MessageSendException {

    public MessageSendReturnedException(String message, Message<?> msg) {
        super(message, msg);
    }

    public MessageSendReturnedException(String message, Message<?> msg, Throwable cause) {
        super(message, msg, cause);
    }
}
