package io.github.hyfsy.frame.core.enhance.dynamic;

import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;

public class Introduction<T> {

    private final Class<T> introductionInterface;
    private final EnhanceBehavior enhanceBehavior;

    public static <T> Introduction<T> create(Class<T> introductionInterface, EnhanceBehavior enhanceBehavior) {
        return new Introduction<>(introductionInterface, enhanceBehavior);
    }

    public static <T> Introduction<T> createByDelegate(Class<T> newInterface, T delegate) {
        return Introduction.create(newInterface, new DelegateIntroductionEnhanceBehavior<>(delegate));
    }

    private Introduction(Class<T> introductionInterface, EnhanceBehavior enhanceBehavior) {
        this.introductionInterface = introductionInterface;
        this.enhanceBehavior = enhanceBehavior;
    }

    public Class<T> getIntroductionInterface() {
        return introductionInterface;
    }

    public EnhanceBehavior getEnhanceBehavior() {
        return enhanceBehavior;
    }

    private static class DelegateIntroductionEnhanceBehavior<T> implements EnhanceBehavior {

        private final T delegate;

        public DelegateIntroductionEnhanceBehavior(T delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object invoke(Invocation invocation) throws Throwable {
            return invocation.getBehavior().invoke(delegate, invocation.getArgs());
        }
    }
}


