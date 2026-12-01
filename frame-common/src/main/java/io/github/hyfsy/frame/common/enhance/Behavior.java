
package io.github.hyfsy.frame.common.enhance;

import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.InvocationTargetException;

/**
 * 抽象行为
 */
public interface Behavior {

    int getModifiers();

    String getName();

    Class<?> getReturnType();

    Class<?>[] getParameterTypes();

    Class<?>[] getExceptionTypes();

    Annotation[] getAnnotations();

    Annotation[] getDeclaredAnnotations();

    Annotation[][] getParameterAnnotations();

    boolean isAccessible();

    void setAccessible(boolean flag);

    Class<?> getDeclaringClass();

    Object invoke(Object obj, Object... args)
            throws IllegalAccessException, InvocationTargetException, InstantiationException;

    AccessibleObject getTarget();

}
