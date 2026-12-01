
package io.github.hyfsy.frame.api.model;

public class ApiResultV4<T> extends DTO {

    private static final long serialVersionUID = 1L;

    /**
     * API id
     */
    protected Integer apiId;
    protected final Status status = new Status();
    protected T data;

    protected ApiResultV4(T data) {
        this.data = data;
    }

    public Integer getApiId() {
        return apiId;
    }

    public ApiResultV4<T> setApiId(Integer apiId) {
        this.apiId = apiId;
        return this;
    }

    public Status getStatus() {
        return status;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    @Override
    public String toString() {
        return String.format("Response{apiId[%s], status[%s], data[%s]}", getApiId(), getStatus(), getData());
    }
}
