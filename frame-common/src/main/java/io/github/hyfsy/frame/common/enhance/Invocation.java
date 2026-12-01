
package io.github.hyfsy.frame.common.enhance;

public interface Invocation {
    Object invoke() throws Throwable;

    Object getTarget();

    Behavior getBehavior();

    Object[] getArgs();
}
