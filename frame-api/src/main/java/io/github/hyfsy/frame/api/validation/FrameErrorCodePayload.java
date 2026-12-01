
package io.github.hyfsy.frame.api.validation;

import io.github.hyfsy.frame.api.ErrorCode;
import io.github.hyfsy.frame.api.FrameErrorCode;

public class FrameErrorCodePayload {

    public static class SystemError extends ErrorCodePayload {
        @Override
        public ErrorCode errorCode() {
            return FrameErrorCode.INTERNAL_ERROR;
        }
    }

    public static class BusinessError extends ErrorCodePayload {
        @Override
        public ErrorCode errorCode() {
            return FrameErrorCode.BUSINESS_ERROR;
        }
    }
}
