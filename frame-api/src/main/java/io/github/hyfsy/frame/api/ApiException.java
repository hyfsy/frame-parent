
package io.github.hyfsy.frame.api;

import io.github.hyfsy.frame.common.exception.FrameRuntimeException;

public class ApiException extends FrameRuntimeException {

    private int apiId;
    private int errorCode;
    private String errorMessage;
    private String errorInfo;

    public ApiException(int apiId, int errorCode, String errorMessage, String errorInfo, Throwable cause) {
        super(cause);
        this.apiId = apiId;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.errorInfo = errorInfo;
    }

    public int getApiId() {
        return apiId;
    }

    public void setApiId(int apiId) {
        this.apiId = apiId;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(int errorCode) {
        this.errorCode = errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public String getErrorInfo() {
        return errorInfo;
    }

    public void setErrorInfo(String errorInfo) {
        this.errorInfo = errorInfo;
    }

    @Override
    public String getMessage() {
        return String.format("ApiException{apiId[%s], errorCode[%s], errorMessage[%s], errorInfo[%s]}", getApiId(),
            getErrorCode(), getErrorMessage(), getErrorInfo());
    }
}
