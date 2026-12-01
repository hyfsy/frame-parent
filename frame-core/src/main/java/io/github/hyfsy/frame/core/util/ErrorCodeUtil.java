
package io.github.hyfsy.frame.core.util;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.SimpleErrorCode;

public class ErrorCodeUtil {

    public static ErrorCode createErrorCode(int code, String name, String msg) {
        return new SimpleErrorCode(code, msg, name);
    }

    public static ErrorCode changeErrorInfo(ErrorCode errorCode, String errorInfo) {
        return new SimpleErrorCode(errorCode.getCode(), errorInfo, errorCode.name());
    }

}
