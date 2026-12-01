
package io.github.hyfsy.frame.message.transaction.table;

import io.github.hyfsy.frame.message.MessageException;

/**
 * 消息持久化异常
 */
public class MessagePersistenceException extends MessageException {

    public MessagePersistenceException(String message) {
        super(message);
    }

    public MessagePersistenceException(String message, Throwable cause) {
        super(message, cause);
    }

}
