

package io.github.hyfsy.frame.api;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

import java.util.Arrays;

/**
 * 业务运行时异常
 *
 * @since 1.0.0
 * @author hyf
 */
public class BusinessException extends FrameRuntimeException {

    private final ErrorCode errorCode;
    @Deprecated
    private final String errorInfo;
    private final Object[] args;

    public BusinessException(ErrorCode errorCode) {
        this(errorCode, errorCode.getMsg(), errorCode.getMsg());
    }

    public BusinessException(ErrorCode errorCode, String errorMessage) {
        this(errorCode, errorMessage, errorCode.getMsg());
    }

    public BusinessException(ErrorCode errorCode, String errorMessage, Throwable cause) {
        this(errorCode, errorMessage, errorCode.getMsg(), cause);
    }

    @Deprecated
    public BusinessException(ErrorCode errorCode, String errorMessage, String errorInfo) {
        this(errorCode, null, errorMessage, errorInfo);
    }

    @Deprecated
    public BusinessException(ErrorCode errorCode, String errorMessage, String errorInfo, Throwable cause) {
        this(errorCode, null, errorMessage, errorInfo, cause);
    }

    public BusinessException(ErrorCode errorCode, Object[] args) {
        this(errorCode, args, errorCode.getMsg(), errorCode.getMsg());
    }

    public BusinessException(ErrorCode errorCode, Object[] args, Throwable cause) {
        this(errorCode, args, errorCode.getMsg(), errorCode.getMsg(), cause);
    }

    public BusinessException(ErrorCode errorCode, Object[] args, String errorMessage) {
        this(errorCode, args, errorMessage, errorCode.getMsg());
    }

    public BusinessException(ErrorCode errorCode, Object[] args, String errorMessage, Throwable cause) {
        this(errorCode, args, errorMessage, errorCode.getMsg(), cause);
    }

    @Deprecated
    public BusinessException(ErrorCode errorCode, Object[] args, String errorMessage, String errorInfo) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorInfo = errorInfo;
        this.args = args;
    }

    @Deprecated
    public BusinessException(ErrorCode errorCode, Object[] args, String errorMessage, String errorInfo,
        Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
        this.errorInfo = errorInfo;
        this.args = args;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return getLocalizedMessage();
    }

    @Deprecated
    public String getErrorInfo() {
        return errorInfo;
    }

    public Object[] getArgs() {
        return args;
    }

    // logback bug导致扩展 getLocalizedMessage 方法没法输出国际化消息，改为扩展 getMessage
    @Override
    public String getMessage() {
        String message = super.getMessage();
        if (message == null || message.isEmpty()
            || args == null || args.length == 0) {
            return message;
        }
        message = message + " (args: " + Arrays.asList(args) + ")";
        // message = MessageFormat.format(message, args);
        return message;
    }

}
