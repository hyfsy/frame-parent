

package io.github.hyfsy.frame.core.exception.webmvc;

import javax.servlet.http.HttpServletRequest;

import io.github.hyfsy.frame.core.exception.ApiExceptionControllerAdvice;
import io.github.hyfsy.frame.core.exception.ErrorResponse;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * v4 api异常处理
 *
 * @since 1.0.0
 * @author hyf
 */
public class TracedApiExceptionControllerAdvice extends ApiExceptionControllerAdvice {

    public static final String REQUEST_ID_ATTRIBUTE = "requestId";

    @Autowired
    private HttpServletRequest request;

    @Override
    protected <T> ErrorResponse<T> customErrorResponse(ErrorResponse<T> response) {
        Object requestId = request.getAttribute(REQUEST_ID_ATTRIBUTE);
        if (requestId == null) {
            return response;
        }
        return TracedErrorResponse.of(response, String.valueOf(requestId));
    }
}
