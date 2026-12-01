

package io.github.hyfsy.frame.api;

/**
 * 系统错误码
 *
 * @since 1.0.0
 * @author hyf
 */
public enum FrameErrorCode implements ErrorCode {

    INTERNAL_ERROR(1, "服务器错误！"), //
    BUSINESS_ERROR(2, "业务错误！"), //
    PARAM_VALIDATE_ERROR(3, "参数校验失败！"), //
    ;

    private final int code;
    private final String msg;

    FrameErrorCode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public int getCode() {
        return code;
    }

    public String getMsg() {
        return msg;
    }
}
