

package io.github.hyfsy.frame.core.route;

import io.github.hyfsy.frame.common.concurrent.Baggage;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class RouteRunnable implements Runnable {

    private final Runnable delegate;
    private final Baggage baggage;

    private RouteRunnable(Runnable delegate) {
        this.delegate = delegate;
        this.baggage = Baggage.get();
    }

    public static Runnable of(Runnable delegate) {
        return new RouteRunnable(delegate);
    }

    @Override
    public void run() {
        Baggage baggage = Baggage.get();
        Baggage.set(this.baggage);
        try {
            delegate.run();
        } finally {
            if (baggage == null) {
                Baggage.remove();
            } else {
                Baggage.set(baggage);
            }
        }

    }

    // @Deprecated
    // public Runnable getOrigin() {
    //     return getDelegate();
    // }

    public Runnable getDelegate() {
        return delegate;
    }
}
