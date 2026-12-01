
package io.github.hyfsy.frame.core.util;

import java.util.List;
import java.util.function.Function;

import org.springframework.util.Assert;

import io.github.hyfsy.frame.api.BusinessException;
import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.i18n.I18N;
import io.github.hyfsy.frame.api.model.*;

public class ApiResultV4Util {

    public static void checkResponse(ApiResultV4<?> response) {
        if (isFailed(response)) {
            throw new BusinessException(parseErrorCode(response));
        }
    }

    public static void checkResponse(ApiResultV4<?> response, ErrorCode errorCode) {
        if (isFailed(response)) {
            throw new BusinessException(errorCode);
        }
    }

    public static void checkResponse(ApiResultV4<?> response, ErrorCode errorCode, Object[] args) {
        if (isFailed(response)) {
            throw new BusinessException(errorCode, args);
        }
    }

    public static void checkResponse(ApiResultV4<?> response, String errorMessage) {
        if (isFailed(response)) {
            throw new BusinessException(parseErrorCode(response), errorMessage);
        }
    }

    public static void checkResponse(ApiResultV4<?> response, ErrorCode errorCode, String errorMessage) {
        if (isFailed(response)) {
            throw new BusinessException(errorCode, errorMessage);
        }
    }

    public static void checkResponse(ApiResultV4<?> response, ErrorCode errorCode, Object[] args, String errorMessage) {
        if (isFailed(response)) {
            throw new BusinessException(errorCode, args, errorMessage);
        }
    }

    public static boolean isFailed(ApiResultV4<?> response) {
        Assert.notNull(response, "response is null");
        return !response.getStatus().isSuccess();
    }

    public static ErrorCode parseErrorCode(ApiResultV4<?> response) {
        Status status = response.getStatus();
        Assert.state(!status.isSuccess(), "response is success");
        return ErrorCodeUtil.createErrorCode(status.getErrorCode(), status.getErrorMessage(), status.getErrorInfo());
    }

    public static void mergeErrorCode(ApiResultV4<?> response, ErrorCode errorCode, Object... args) {
        response.getStatus().setSuccess(false).setErrorCode(errorCode.getCode()).setErrorMessage(errorCode.name())
            .setErrorInfo(I18N.getMessage(errorCode, args));
    }

    @Deprecated
    public static <S, T> PageResponse<T> copyAndMap(PageResponse<S> sourceResponse, Function<List<S>, List<T>> mapper) {
        PageResponse<T> targetResponse = PageResponse.success(null, 0, 0, 0);
        copy(sourceResponse, targetResponse);
        targetResponse.setTotal(sourceResponse.getTotal());
        targetResponse.setPageNum(sourceResponse.getPageNum());
        targetResponse.setPageSize(sourceResponse.getPageSize());
        map(sourceResponse, targetResponse, mapper);
        return targetResponse;
    }

    public static <S, T> PageResponseV2<T> copyAndMap(PageResponseV2<S> sourceResponse,
        Function<List<S>, List<T>> mapper) {
        PageResponseV2<T> targetResponse = PageResponseV2.success(null, 0, 0, 0);
        copy(sourceResponse, targetResponse);
        targetResponse.setTotal(sourceResponse.getTotal());
        targetResponse.setPageNum(sourceResponse.getPageNum());
        targetResponse.setPageSize(sourceResponse.getPageSize());
        map(sourceResponse, targetResponse, mapper);
        return targetResponse;
    }

    public static <S, T> ListResponse<T> copyAndMap(ListResponse<S> sourceResponse, Function<List<S>, List<T>> mapper) {
        ListResponse<T> targetResponse = ListResponse.success();
        copy(sourceResponse, targetResponse);
        map(sourceResponse, targetResponse, mapper);
        return targetResponse;
    }

    public static <S, T> Response<T> copyAndMap(ApiResultV4<S> sourceResponse, Function<S, T> mapper) {
        Response<T> targetResponse = Response.success(null);
        copy(sourceResponse, targetResponse);
        map(sourceResponse, targetResponse, mapper);
        return targetResponse;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static <S, T> ApiResultV4<T> map(ApiResultV4<S> sourceResponse, Function<S, T> mapper) {
        ((ApiResultV4)sourceResponse).setData(mapper.apply(sourceResponse.getData()));
        return (ApiResultV4)sourceResponse;
    }

    public static <S, T> void copy(ApiResultV4<S> sourceResponse, ApiResultV4<T> targetResponse) {
        targetResponse.setApiId(sourceResponse.getApiId());
        Status sourceStatus = sourceResponse.getStatus();
        Status targetStatus = targetResponse.getStatus();
        targetStatus.setSuccess(sourceStatus.isSuccess());
        targetStatus.setErrorCode(sourceStatus.getErrorCode());
        targetStatus.setErrorMessage(sourceStatus.getErrorMessage());
        targetStatus.setErrorInfo(sourceStatus.getErrorInfo());
    }

    private static <S, T> void map(ApiResultV4<S> sourceResponse, ApiResultV4<T> targetResponse,
        Function<S, T> mapper) {
        targetResponse.setData(mapper.apply(sourceResponse.getData()));
    }
}
