
package io.github.hyfsy.frame.message.config;

import java.io.Serializable;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;

import io.github.hyfsy.frame.message.transaction.phasecommit.PhaseCommitMessageTransactional;
import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.MethodMatcher;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractPointcutAdvisor;
import org.springframework.aop.support.ComposablePointcut;
import org.springframework.aop.support.annotation.AnnotationMatchingPointcut;

public class MessageTransactionalAdvisor extends AbstractPointcutAdvisor {

    private final Class<? extends Annotation> messageTransactionalAnnotationType =
        PhaseCommitMessageTransactional.class;

    private final MethodInterceptor interceptor;
    private final Pointcut pointcut;

    public MessageTransactionalAdvisor(MethodInterceptor methodInterceptor) {
        if (methodInterceptor == null) {
            this.interceptor = NoopMethodInterceptor.INSTANCE;
            this.pointcut = FalsePointcut.INSTANCE;
        } else {
            this.interceptor = methodInterceptor;
            this.pointcut = createPointcut();
        }
    }

    @Override
    public Pointcut getPointcut() {
        return this.pointcut;
    }

    @Override
    public Advice getAdvice() {
        return this.interceptor;
    }

    private Pointcut createPointcut() {
        Pointcut cpc = new AnnotationMatchingPointcut(messageTransactionalAnnotationType, true);
        Pointcut mpc = new AnnotationMatchingPointcut(null, messageTransactionalAnnotationType, true);
        ComposablePointcut pointcut = new ComposablePointcut(cpc);
        pointcut.union(mpc);
        return pointcut;
    }

    private static class NoopMethodInterceptor implements MethodInterceptor {

        public static final NoopMethodInterceptor INSTANCE = new NoopMethodInterceptor();

        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            return invocation.proceed();
        }
    }

    private static class FalsePointcut implements Pointcut, Serializable {

        public static final FalsePointcut INSTANCE = new FalsePointcut();

        @Override
        public ClassFilter getClassFilter() {
            return clazz -> false;
        }

        @Override
        public MethodMatcher getMethodMatcher() {
            return new MethodMatcher() {
                @Override
                public boolean matches(Method method, Class<?> targetClass) {
                    return false;
                }

                @Override
                public boolean isRuntime() {
                    return false;
                }

                @Override
                public boolean matches(Method method, Class<?> targetClass, Object... args) {
                    return false;
                }
            };
        }
    }
}
