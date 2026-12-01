
package io.github.hyfsy.frame.message;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

/**
 * 消息异常
 */
public class MessageException extends FrameRuntimeException {

    public MessageException(String message) {
        super(message);
    }

    public MessageException(String message, Throwable cause) {
        super(message, cause);
    }

}
