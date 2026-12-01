package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.Behavior;
import io.github.hyfsy.frame.common.enhance.EnhanceMethod;

import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.InvocationTargetException;

/**
 * 暂不支持构造器的部分功能
 */
public class ExperimentConstructorBehavior implements Behavior {

    private final Object bean;

    public ExperimentConstructorBehavior(Object bean) {
        this.bean = bean;
    }

    @Override
    public int getModifiers() {
        throw new UnsupportedOperationException();
    }

    @Override
    public String getName() {
        return EnhanceMethod.CONSTRUCTOR;
    }

    @Override
    public Class<?> getReturnType() {
        return void.class;
    }

    @Override
    public Class<?>[] getParameterTypes() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Class<?>[] getExceptionTypes() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Annotation[] getAnnotations() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Annotation[] getDeclaredAnnotations() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Annotation[][] getParameterAnnotations() {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isAccessible() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void setAccessible(boolean flag) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Class<?> getDeclaringClass() {
        return bean.getClass();
    }

    @Override
    public Object invoke(Object obj, Object... args) throws IllegalAccessException, InvocationTargetException, InstantiationException {
        return bean;
    }

    @Override
    public AccessibleObject getTarget() {
        throw new UnsupportedOperationException();
    }
}
