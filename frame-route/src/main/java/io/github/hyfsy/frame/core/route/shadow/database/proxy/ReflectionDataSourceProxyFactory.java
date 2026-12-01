package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;

public abstract class ReflectionDataSourceProxyFactory implements DataSourceProxyFactory {

    protected <T> T get(Object object, String fieldName) {
        Field field = ReflectionUtils.findField(object.getClass(), fieldName);
        field.setAccessible(true);
        return (T) ReflectionUtils.getField(field, object);
    }

    protected void set(Object object, String fieldName, Object fieldValue) {
        Field field = ReflectionUtils.findField(object.getClass(), fieldName);
        field.setAccessible(true);
        ReflectionUtils.setField(field, object, fieldValue);
    }
}
