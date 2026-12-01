
package io.github.hyfsy.common.exception;

public class SystemRuntimeException extends RuntimeException {

    public String getOrigMessage() {
        return null;
    }

    public int getErrorCode() {
        return -1;
    }

    public Object[] getArgs() {
        return null;
    }
}
