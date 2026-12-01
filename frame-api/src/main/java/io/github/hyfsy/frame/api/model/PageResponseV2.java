
package io.github.hyfsy.frame.api.model;

import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.I18N;

/**
 * 转为原始类型
 */
public class PageResponseV2<T> extends ApiResultV4<List<T>> {

    private static final long serialVersionUID = 1L;

    private int pageNum;
    private int pageSize;
    private int total;

    private PageResponseV2() {
        this(null);
    }

    private PageResponseV2(List<T> data) {
        super(data);
    }

    public static <T> PageResponseV2<T> success(List<T> data, int total, int pageNum, int pageSize) {
        return new PageResponseV2<>(data).setTotal(total).setPageNum(pageNum).setPageSize(pageSize);
    }

    @Deprecated
    public static <T> PageResponseV2<T> failed(ErrorCode errorCode, String errorInfo) {
        return failed(errorCode.getCode(), errorCode.name(), errorInfo);
    }

    @Deprecated
    public static <T> PageResponseV2<T> failed(int errorCode, String errorMessage, String errorInfo) {
        PageResponseV2<T> response = new PageResponseV2<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode).setErrorMessage(errorMessage)
            .setErrorInfo(errorInfo);
        return response;
    }

    public static <T> PageResponseV2<T> failed(ErrorCode errorCode) {
        return failed(errorCode, (Object[])null);
    }

    public static <T> PageResponseV2<T> failed(ErrorCode errorCode, Object... args) {
        PageResponseV2<T> response = new PageResponseV2<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode.getCode()).setErrorMessage(errorCode.name())
            .setErrorInfo(I18N.getMessage(errorCode, args));
        return response;
    }

    public List<T> getData() {
        if (null == data) {
            return Collections.emptyList();
        }
        return data;
    }

    public int getPageNum() {
        return pageNum;
    }

    public PageResponseV2<T> setPageNum(int pageNum) {
        this.pageNum = pageNum;
        return this;
    }

    public int getPageSize() {
        return pageSize;
    }

    public PageResponseV2<T> setPageSize(int pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    public int getTotal() {
        return total;
    }

    public PageResponseV2<T> setTotal(int total) {
        this.total = total;
        return this;
    }

    @Override
    public String toString() {
        return String.format("Response{apiId[%s], status[%s], page[num|%s|size|%s|total|%s], data[%s]}", getApiId(),
            getStatus(), getPageNum(), getPageSize(), getTotal(), getData());
    }
}
