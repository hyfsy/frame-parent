
package io.github.hyfsy.frame.message.rabbitmq.exception;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;

/**
 * 适配高低版本不兼容问题
 */
public class ListenerExecutionFailedException extends AmqpException {

    private final Message failedMessage;

    /**
     * Constructor for ListenerExecutionFailedException.
     * 
     * @param msg the detail message
     * @param cause the exception thrown by the listener method
     * @param failedMessage the message that failed
     */
    public ListenerExecutionFailedException(String msg, Throwable cause, Message failedMessage) {
        super(msg, cause);
        this.failedMessage = failedMessage;
    }

    public Message getFailedMessage() {
        return this.failedMessage;
    }

}
