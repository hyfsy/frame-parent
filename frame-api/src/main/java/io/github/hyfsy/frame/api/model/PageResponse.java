
package io.github.hyfsy.frame.api.model;

import java.util.Collections;
import java.util.List;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.I18N;

/**
 * @deprecated {@link PageResponseV2}
 */
@Deprecated
public class PageResponse<T> extends ApiResultV4<List<T>> {

    private static final long serialVersionUID = 1L;

    private Integer pageNum;
    private Integer pageSize;
    private Integer total;

    private PageResponse() {
        this(null);
    }

    private PageResponse(List<T> data) {
        super(data);
    }

    @Deprecated
    public static <T> PageResponse<T> success(List<T> data) {
        return success(data, null);
    }

    @Deprecated
    public static <T> PageResponse<T> success(List<T> data, Integer total) {
        return success(data, total, null, null);
    }

    public static <T> PageResponse<T> success(List<T> data, Integer total, Integer pageNum, Integer pageSize) {
        return new PageResponse<>(data).setTotal(total).setPageNum(pageNum).setPageSize(pageSize);
    }

    @Deprecated
    public static <T> PageResponse<T> failed(ErrorCode errorCode, String errorInfo) {
        return failed(errorCode.getCode(), errorCode.name(), errorInfo);
    }

    @Deprecated
    public static <T> PageResponse<T> failed(Integer errorCode, String errorMessage, String errorInfo) {
        PageResponse<T> response = new PageResponse<>();
        response.getStatus().setSuccess(false).setErrorCode(errorCode).setErrorMessage(errorMessage)
            .setErrorInfo(errorInfo);
        return response;
    }

    public static <T> PageResponse<T> failed(ErrorCode errorCode) {
        return failed(errorCode, (Object[])null);
    }

    public static <T> PageResponse<T> failed(ErrorCode errorCode, Object... args) {
        PageResponse<T> response = new PageResponse<>();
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

    public Integer getPageNum() {
        if (pageNum == null) {
            return 0;
        }
        return pageNum;
    }

    public PageResponse<T> setPageNum(Integer pageNum) {
        this.pageNum = pageNum;
        return this;
    }

    public Integer getPageSize() {
        if (pageSize == null) {
            return 0;
        }
        return pageSize;
    }

    public PageResponse<T> setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
        return this;
    }

    public Integer getTotal() {
        if (total == null) {
            return 0;
        }
        return total;
    }

    public PageResponse<T> setTotal(Integer total) {
        this.total = total;
        return this;
    }

    @Override
    public String toString() {
        return String.format("Response{apiId[%s], status[%s], page[num|%s|size|%s|total|%s], data[%s]}", getApiId(),
            getStatus(), getPageNum(), getPageSize(), getTotal(), getData());
    }
}
