package io.github.hyfsy.frame.common.reflect;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

public class ReflectException extends FrameRuntimeException {

    public ReflectException() {
        super();
    }

    public ReflectException(String message) {
        super(message);
    }

    public ReflectException(String message, Throwable cause) {
        super(message, cause);
    }

    public ReflectException(Throwable cause) {
        super(cause);
    }

}
