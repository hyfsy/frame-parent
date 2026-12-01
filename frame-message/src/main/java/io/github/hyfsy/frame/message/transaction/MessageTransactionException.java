
package io.github.hyfsy.frame.message.transaction;

import io.github.hyfsy.frame.message.MessageException;

/**
 * 事务消息异常
 */
public class MessageTransactionException extends MessageException {

    public MessageTransactionException(String message) {
        super(message);
    }

    public MessageTransactionException(String message, Throwable cause) {
        super(message, cause);
    }

}
