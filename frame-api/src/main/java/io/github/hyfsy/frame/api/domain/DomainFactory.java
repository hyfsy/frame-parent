
package io.github.hyfsy.frame.api.domain;

import java.lang.reflect.Constructor;
import java.util.Arrays;
import java.util.List;

import io.github.hyfsy.frame.common.spi.SpiLoader;
import io.github.hyfsy.frame.api.spi.DomainFactorySpi;

public class DomainFactory {

    private static DomainFactorySpi domainFactorySpi = new DefaultDomainFactorySpi();

    static {
        List<DomainFactorySpi> domainFactorySpis = SpiLoader.load(DomainFactorySpi.class);
        if (!domainFactorySpis.isEmpty()) {
            domainFactorySpi = domainFactorySpis.get(0);
        }
    }

    public static <T> T create(Class<T> requiredType) {
        return domainFactorySpi.create(requiredType);
    }

    public static <T> T create(Class<T> requiredType, Object... params) {
        return domainFactorySpi.create(requiredType, params);
    }

    private static class DefaultDomainFactorySpi implements DomainFactorySpi {
        @Override
        public <T> T create(Class<T> requiredType) {
            try {
                return requiredType.newInstance();
            } catch (Exception e) {
                throw new IllegalStateException("Create entity failed", e);
            }
        }

        @Override
        public <T> T create(Class<T> requiredType, Object... params) {
            try {
                Constructor<T> constructor =
                    requiredType.getConstructor(Arrays.stream(params).map(Object::getClass).toArray(Class[]::new));
                return constructor.newInstance(params);
            } catch (Exception e) {
                throw new IllegalStateException("Create entity failed", e);
            }
        }
    }
}
