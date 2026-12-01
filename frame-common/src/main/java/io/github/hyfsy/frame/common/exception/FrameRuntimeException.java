
package io.github.hyfsy.frame.common.exception;

/**
 * 主异常
 *
 * @since 1.0.0
 * @author hyf
 */
public class FrameRuntimeException extends RuntimeException {

    public FrameRuntimeException() {
        super();
    }

    public FrameRuntimeException(String message) {
        super(message);
    }

    public FrameRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }

    public FrameRuntimeException(Throwable cause) {
        super(cause);
    }

}
