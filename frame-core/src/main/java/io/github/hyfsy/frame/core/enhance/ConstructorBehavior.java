package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.Behavior;
import io.github.hyfsy.frame.common.enhance.EnhanceMethod;

import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class ConstructorBehavior implements Behavior {

    private final Constructor<?> constructor;

    public ConstructorBehavior(Constructor<?> constructor) {
        this.constructor = constructor;
    }

    @Override
    public int getModifiers() {
        return constructor.getModifiers();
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
        return constructor.getParameterTypes();
    }

    @Override
    public Class<?>[] getExceptionTypes() {
        return constructor.getExceptionTypes();
    }

    @Override
    public Annotation[] getAnnotations() {
        return constructor.getAnnotations();
    }

    @Override
    public Annotation[] getDeclaredAnnotations() {
        return constructor.getDeclaredAnnotations();
    }

    @Override
    public Annotation[][] getParameterAnnotations() {
        return constructor.getParameterAnnotations();
    }

    @Override
    public boolean isAccessible() {
        return constructor.isAccessible();
    }

    @Override
    public void setAccessible(boolean flag) {
        constructor.setAccessible(flag);
    }

    @Override
    public Class<?> getDeclaringClass() {
        return constructor.getDeclaringClass();
    }

    @Override
    public Object invoke(Object obj, Object... args) throws IllegalAccessException, InvocationTargetException, InstantiationException {
        return constructor.newInstance(args);
    }

    @Override
    public AccessibleObject getTarget() {
        return constructor;
    }
}
