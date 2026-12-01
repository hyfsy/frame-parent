

package io.github.hyfsy.frame.core.domain;

/**
 * @deprecated {@link io.github.hyfsy.frame.api.domain.DomainFactory}
 */
@Deprecated
public class DomainFactory {

    public static <T> T create(Class<T> requiredType) {
        return io.github.hyfsy.frame.api.domain.DomainFactory.create(requiredType);
    }

    public static <T> T create(Class<T> requiredType, Object... params) {
        return io.github.hyfsy.frame.api.domain.DomainFactory.create(requiredType, params);
    }
}
