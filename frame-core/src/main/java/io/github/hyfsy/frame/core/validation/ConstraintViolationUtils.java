
package io.github.hyfsy.frame.core.validation;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Payload;

import io.github.hyfsy.frame.api.validation.ErrorCodePayload;
import io.github.hyfsy.frame.api.validation.ErrorCodePayloadRegistry;

public class ConstraintViolationUtils {

    @SuppressWarnings("unchecked")
    public static ErrorCodePayload getErrorCodePayload(ConstraintViolation<?> constraintViolation, ErrorCodePayloadRegistry errorCodePayloadRegistry) {
        Set<Class<? extends Payload>> payloads = constraintViolation.getConstraintDescriptor().getPayload();
        ErrorCodePayload errorCodePayload = null;
        for (Class<? extends Payload> payloadClass : payloads) {
            if (!(ErrorCodePayload.class.isAssignableFrom(payloadClass))) {
                continue;
            }
            errorCodePayload = errorCodePayloadRegistry.get((Class<? extends ErrorCodePayload>) payloadClass);
            if (errorCodePayload != null) {
                break;
            }
        }

        if (errorCodePayload == null) {
            errorCodePayload = ErrorCodePayload.Validation.INSTANCE;
        }
        return errorCodePayload;
    }
}
