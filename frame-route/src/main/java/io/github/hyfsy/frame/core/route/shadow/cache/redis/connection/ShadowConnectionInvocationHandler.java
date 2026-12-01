package io.github.hyfsy.frame.core.route.shadow.cache.redis.connection;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

import io.github.hyfsy.frame.core.route.shadow.ValueReference;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;

public class ShadowConnectionInvocationHandler implements InvocationHandler {

    private static final Object EXECUTED = new Object();

    private final Object target;

    public ShadowConnectionInvocationHandler(Object target) {
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

        // DecoratedRedisConnection
        if ("getDelegate".equals(method.getName())) {
            return target;
        }

        Class<?> declaringClass = method.getDeclaringClass();

        ValueReference<Object> specialExecuted = new ValueReference<>();
        Object result = null;

        if (specialExecuted.value() == null) {
            result = match(declaringClass, method, RedisShadowTable.CLUSTER_SPECIAL_TABLE, invocationHandler -> {
                try {
                    return invocationHandler.invoke(proxy, method, args, target);
                } finally {
                    specialExecuted.value(EXECUTED);
                }
            });
        }

        if (specialExecuted.value() == null) {
            result = match(declaringClass, method, RedisShadowTable.CLUSTER_TABLE, keyIndexes -> {
                for (int keyIndex : keyIndexes) {
                    if (keyIndex == RedisShadowTable.IDX_RETURN) {
                        try {
                            Object r = method.invoke(proxy, args);
                            r = RedisShadowTable.shadow(r);
                            return r;
                        } finally {
                            specialExecuted.value(EXECUTED);
                        }
                    }
                    else {
                        args[keyIndex] = RedisShadowTable.shadow(args[keyIndex]);
                    }
                }
                return null;
            });
        }

        if (specialExecuted.value() != null) {
            return result;
        }
        else {
            return method.invoke(target, args);
        }
    }

    private static <K, V> Object match(Class<?> declaringClass, Method method, Map<Class<?>, Map<K, V>> map, Call<V> function) throws Throwable {

        Map<K, V> methodMap = map.get(declaringClass);
        if (methodMap != null) {
            for (Map.Entry<K, V> methodMapEntry : methodMap.entrySet()) {
                if (method.getName().equals(methodMapEntry.getKey())) {
                    return function.call(methodMapEntry.getValue());
                }
            }
            return null;
        }

        for (Map.Entry<Class<?>, Map<K, V>> classMapEntry : map.entrySet()) {
            if (declaringClass.isAssignableFrom(classMapEntry.getKey())) {
                Map<K, V> methodMap2 = classMapEntry.getValue();
                for (Map.Entry<K, V> methodMapEntry : methodMap2.entrySet()) {
                    if (method.getName().equals(methodMapEntry.getKey())) {
                        return function.call(methodMapEntry.getValue());
                    }
                }
            }
        }
        return null;
    }

    @FunctionalInterface
    private static interface Call<T> {
        Object call(T t) throws Throwable;
    }
}
