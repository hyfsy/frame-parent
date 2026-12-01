package io.github.hyfsy.frame.api;

public interface ErrorCodeTransformer {

    String getCode(ErrorCode errorCode);

    default String getDefaultMessage(ErrorCode errorCode) {
        return errorCode.getMsg();
    }

    public static final ErrorCodeTransformer CODE = new CodeErrorCodeTransformer();
    public static final ErrorCodeTransformer MSG = new MsgErrorCodeTransformer();

    public static class CodeErrorCodeTransformer implements ErrorCodeTransformer {

        @Override
        public String getCode(ErrorCode errorCode) {
            return String.valueOf(errorCode.getCode());
        }
    }

    public static class MsgErrorCodeTransformer implements ErrorCodeTransformer {

        @Override
        public String getCode(ErrorCode errorCode) {
            return errorCode.getMsg();
        }
    }
}
