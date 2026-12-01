

package io.github.hyfsy.frame.api;

/**
 * @deprecated {@link SimpleErrorCode}
 */
@Deprecated
public class CommonErrorCode implements ErrorCode {

    private final int code;
    private final String msg;
    private final String name;

    public CommonErrorCode(int code, String msg) {
        this(code, msg, "COMMON");
    }

    public CommonErrorCode(int code, String msg, String name) {
        this.code = code;
        this.msg = msg;
        this.name = name;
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

}
