
package io.github.hyfsy.frame.common.concurrent;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;

public class Wrappers {

    private static final List<RunnableWrapper> runnableWrappers = new CopyOnWriteArrayList<>();
    private static final List<CallableWrapper> callableWrappers = new CopyOnWriteArrayList<>();

    public static Runnable wrap(Runnable r) {
        for (RunnableWrapper wrapper : runnableWrappers) {
            r = wrapper.wrap(r);
        }
        return r;
    }

    public static <V> Callable<V> wrap(Callable<V> c) {
        for (CallableWrapper wrapper : callableWrappers) {
            c = wrapper.wrap(c);
        }
        return c;
    }

    public static void addWrapper(RunnableWrapper wrapper) {
        runnableWrappers.add(wrapper);
    }

    public static void addWrapper(CallableWrapper wrapper) {
        callableWrappers.add(wrapper);
    }

    public static List<RunnableWrapper> getRunnableWrappers() {
        return runnableWrappers;
    }

    public static List<CallableWrapper> getCallableWrappers() {
        return callableWrappers;
    }

    @FunctionalInterface
    public interface RunnableWrapper {
        Runnable wrap(Runnable r);
    }

    @FunctionalInterface
    public interface CallableWrapper {
        <V> Callable<V> wrap(Callable<V> c);
    }
}
