
package io.github.hyfsy.frame.core.route.governance.lossless;

import java.util.concurrent.atomic.AtomicBoolean;

public class LosslessState {

    private static final AtomicBoolean registered = new AtomicBoolean(false);
    private static final AtomicBoolean warmedUp = new AtomicBoolean(false);
    private static final AtomicBoolean terminating = new AtomicBoolean(false);

    public static boolean isRegistered() {
        return registered.get();
    }

    public static boolean isWarmedUp() {
        return warmedUp.get();
    }

    public static boolean isTerminating() {
        return terminating.get();
    }

    public static boolean markRegistered() {
        return registered.compareAndSet(false, true);
    }

    public static boolean markWarmedUp() {
        return warmedUp.compareAndSet(false, true);
    }

    public static boolean markTerminating() {
        return terminating.compareAndSet(false, true);
    }
}
