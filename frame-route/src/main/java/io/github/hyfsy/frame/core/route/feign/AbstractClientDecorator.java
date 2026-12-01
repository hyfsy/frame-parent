
package io.github.hyfsy.frame.core.route.feign;

import feign.Client;

public abstract class AbstractClientDecorator implements Client {

    private final Client delegate;

    public AbstractClientDecorator(Client delegate) {
        this.delegate = delegate;
    }

    protected Client getDelegate() {
        return delegate;
    }

}
