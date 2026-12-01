

package io.github.hyfsy.frame.api.model;

import java.io.Serializable;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class Status implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 请求成功状态
     */
    private boolean success = true;
    /**
     * 开发人员排查错误，如 10001
     */
    private Integer errorCode;
    /**
     * 开发人员排查错误，如：ERR_CONNECTION
     */
    private String errorMessage;
    /**
     * 提示用户的信息，如 新增demo失败
     */
    private String errorInfo;

    public boolean isSuccess() {
        return this.success;
    }

    public Status setSuccess(boolean success) {
        this.success = success;
        return this;
    }

    public Integer getErrorCode() {
        return this.errorCode;
    }

    public Status setErrorCode(Integer errorCode) {
        this.errorCode = errorCode;
        return this;
    }

    public String getErrorMessage() {
        return this.errorMessage;
    }

    public Status setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        return this;
    }

    public String getErrorInfo() {
        return this.errorInfo;
    }

    public Status setErrorInfo(String errorInfo) {
        this.errorInfo = errorInfo;
        return this;
    }

    @Override
    public String toString() {
        if (success) {
            return "success";
        }
        return String.format("%s|%s|%s", getErrorCode(), getErrorMessage(), getErrorInfo());
    }
}
