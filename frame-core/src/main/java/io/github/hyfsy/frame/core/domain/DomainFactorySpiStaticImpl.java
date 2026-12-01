
package io.github.hyfsy.frame.core.domain;

import io.github.hyfsy.frame.api.spi.DomainFactorySpi;

public class DomainFactorySpiStaticImpl implements DomainFactorySpi {

    @Override
    public <T> T create(Class<T> requiredType) {
        return DomainApplicationContextHelper.getBean(requiredType);
    }

    @Override
    public <T> T create(Class<T> requiredType, Object... params) {
        return DomainApplicationContextHelper.getBean(requiredType, params);
    }
}
