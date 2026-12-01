
package io.github.hyfsy.frame.core.exception.webmvc;

import io.github.hyfsy.frame.core.exception.ErrorResponse;
import io.github.hyfsy.frame.core.util.ApiResultV4Util;

/**
 * 用于无链路追踪的简单查找日志的情况
 * 
 * @param <T>
 */
public class TracedErrorResponse<T> extends ErrorResponse<T> {

    private String requestId;

    public static <T> TracedErrorResponse<T> of(ErrorResponse<T> errorResponse, String requestId) {
        TracedErrorResponse<T> response = new TracedErrorResponse<>();
        ApiResultV4Util.copy(response, errorResponse);
        response.setRequestId(requestId);
        return response;
    }

    public String getRequestId() {
        return requestId;
    }

    public TracedErrorResponse<?> setRequestId(String requestId) {
        this.requestId = requestId;
        return this;
    }
}
