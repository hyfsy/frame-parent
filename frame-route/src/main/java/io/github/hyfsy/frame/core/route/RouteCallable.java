

package io.github.hyfsy.frame.core.route;

import io.github.hyfsy.frame.common.concurrent.Baggage;

import java.util.concurrent.Callable;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */

public class RouteCallable<T> implements Callable<T> {

    private final Callable<T> delegate;
    private final Baggage baggage;

    private RouteCallable(Callable<T> delegate) {
        this.delegate = delegate;
        this.baggage = Baggage.get();
    }

    public static <T> Callable<T> of(Callable<T> delegate) {
        return new RouteCallable<>(delegate);
    }

    @Override
    public T call() throws Exception {
        Baggage baggage = Baggage.get();
        Baggage.set(this.baggage);
        try {
            return delegate.call();
        } finally {
            if (baggage == null) {
                Baggage.remove();
            } else {
                Baggage.set(baggage);
            }
        }
    }

    // @Deprecated
    // public Callable<T> getOrigin() {
    //     return getDelegate();
    // }

    public Callable<T> getDelegate() {
        return delegate;
    }
}
