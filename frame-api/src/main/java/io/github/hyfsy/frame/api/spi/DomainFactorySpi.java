
package io.github.hyfsy.frame.api.spi;

public interface DomainFactorySpi {
    <T> T create(Class<T> requiredType);

    <T> T create(Class<T> requiredType, Object... params);
}
