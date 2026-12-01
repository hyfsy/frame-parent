
package io.github.hyfsy.frame.core.validation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.validation.Payload;

import org.springframework.util.Assert;

import io.github.hyfsy.frame.api.validation.ErrorCodePayload;
import io.github.hyfsy.frame.api.validation.ErrorCodePayloadRegistry;

public class DefaultErrorCodePayloadRegistry implements ErrorCodePayloadRegistry {

    private final Map<Class<? extends Payload>, ErrorCodePayload> payloadMap = new ConcurrentHashMap<>();

    public void register(ErrorCodePayload payload) {
        Assert.notNull(payload, "errorCodePayload must not be null");
        payloadMap.put(payload.getClass(), payload);
    }

    public ErrorCodePayload get(Class<? extends ErrorCodePayload> payloadClass) {
        Assert.notNull(payloadClass, "errorCodePayload must not be null");
        return payloadMap.get(payloadClass);
    }
}
