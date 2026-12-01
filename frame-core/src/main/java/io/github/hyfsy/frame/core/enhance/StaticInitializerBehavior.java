package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.Behavior;
import io.github.hyfsy.frame.common.enhance.EnhanceMethod;

import java.lang.annotation.Annotation;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;

public class StaticInitializerBehavior implements Behavior {

    private static final Class<?>[] EMPTY_CLASS_ARRAY = new Class<?>[0];
    private static final Annotation[] EMPTY_ANNOTATION_ARRAY = new Annotation[0];
    private static final Annotation[][] EMPTY_ANNOTATION_ARRAYS = new Annotation[0][0];

    private final Class<?> clazz;
    private final AccessibleObject accessibleObject;

    public StaticInitializerBehavior(Class<?> clazz) {
        this.clazz = clazz;
        this.accessibleObject = new AccessibleClass(clazz);
    }

    @Override
    public int getModifiers() {
        return Modifier.PUBLIC | Modifier.STATIC | Modifier.FINAL;
    }

    @Override
    public String getName() {
        return EnhanceMethod.STATIC_INITIALIZER;
    }

    @Override
    public Class<?> getReturnType() {
        return void.class;
    }

    @Override
    public Class<?>[] getParameterTypes() {
        return EMPTY_CLASS_ARRAY;
    }

    @Override
    public Class<?>[] getExceptionTypes() {
        return EMPTY_CLASS_ARRAY;
    }

    @Override
    public Annotation[] getAnnotations() {
        return EMPTY_ANNOTATION_ARRAY;
    }

    @Override
    public Annotation[] getDeclaredAnnotations() {
        return EMPTY_ANNOTATION_ARRAY;
    }

    @Override
    public Annotation[][] getParameterAnnotations() {
        return EMPTY_ANNOTATION_ARRAYS;
    }

    @Override
    public boolean isAccessible() {
        return true;
    }

    @Override
    public void setAccessible(boolean flag) {

    }

    @Override
    public Class<?> getDeclaringClass() {
        return clazz;
    }

    @Override
    public Object invoke(Object obj, Object... args) throws IllegalAccessException, InvocationTargetException, InstantiationException {
        return null;
    }

    @Override
    public AccessibleObject getTarget() {
        return accessibleObject;
    }

    private static class AccessibleClass extends AccessibleObject {

        private final Class<?> clazz;

        public AccessibleClass(Class<?> clazz) {
            this.clazz = clazz;
        }

        @Override
        public void setAccessible(boolean flag) throws SecurityException {
        }

        @Override
        public boolean isAccessible() {
            return true;
        }

        @Override
        public <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
            return clazz.getAnnotation(annotationClass);
        }

        @Override
        public <T extends Annotation> T[] getAnnotationsByType(Class<T> annotationClass) {
            return clazz.getAnnotationsByType(annotationClass);
        }

        @Override
        public Annotation[] getDeclaredAnnotations() {
            return clazz.getDeclaredAnnotations();
        }
    }
}
