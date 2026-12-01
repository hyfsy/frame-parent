

package io.github.hyfsy.frame.api;

import java.util.Objects;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class SimpleErrorCode implements ErrorCode {

    private final int code;
    private final String name;
    private final String msg;

    public SimpleErrorCode(int code, String msg) {
        this(code, msg, "UNKNOWN");
    }

    // TODO param order: code, name, msg
    public SimpleErrorCode(int code, String msg, String name) {
        this.code = code;
        this.name = name;
        this.msg = msg;
    }

    @Override
    public int getCode() {
        return this.code;
    }

    @Override
    public String getMsg() {
        return this.msg;
    }

    @Override
    public String name() {
        return this.name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        SimpleErrorCode that = (SimpleErrorCode)o;
        return code == that.code;
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
