

package io.github.hyfsy.frame.api.validation;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public interface ErrorCodePayloadRegistry {

    void register(ErrorCodePayload payload);

    ErrorCodePayload get(Class<? extends ErrorCodePayload> payloadClass);

}
