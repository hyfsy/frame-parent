package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import io.github.hyfsy.frame.core.route.shadow.ValueReference;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.ShadowInfoSupplier;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Map;

public class ShadowKeyInvocationHandler implements InvocationHandler {

    private static final Object EXECUTED = new Object();

    private final Object target;

    public ShadowKeyInvocationHandler(Object target) {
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
            result = match(declaringClass, method, RedisShadowTable.KEY_SPECIAL_TABLE, invocationHandler -> {
                try {
                    return invocationHandler.invoke(proxy, method, args, target);
                } finally {
                    specialExecuted.value(EXECUTED);
                }
            });
        }

        if (specialExecuted.value() == null) {
            result = match(declaringClass, method, RedisShadowTable.TTL_SPECIAL_TABLE, invocationHandler -> {
                try {
                    long ttlMillis = ShadowInfoSupplier.getShadowMillisTTL();
                    if (ttlMillis == -1) { // 忽略，不设置
                        return null;
                    }
                    return invocationHandler.invoke(proxy, method, args, target);
                } finally {
                    specialExecuted.value(EXECUTED);
                }
            });
        }

        // 先ttl
        if (specialExecuted.value() == null) {
            result = match(declaringClass, method, RedisShadowTable.TTL_TABLE, keyIndexes -> {
                long ttlMillis = ShadowInfoSupplier.getShadowMillisTTL();
                if (ttlMillis == -1) { // 忽略，不设置
                    return null;
                }
                for (int keyIndex : keyIndexes) {
                    if (keyIndex == RedisShadowTable.IDX_RETURN) {
                        try {
                            Object r = method.invoke(proxy, args);
                            r = RedisShadowTable.shadowTTL(r, ttlMillis);
                            return r;
                        } finally {
                            specialExecuted.value(EXECUTED);
                        }
                    }
                    boolean withCurrent = false;
                    boolean isSeconds = false;
                    if (keyIndex >= RedisShadowTable.TTL_FLAG_CURRENT) {
                        withCurrent = true;
                        keyIndex -= RedisShadowTable.TTL_FLAG_CURRENT;
                    }
                    if (keyIndex >= RedisShadowTable.TTL_FLAG_SECONDS) {
                        isSeconds = true;
                        keyIndex -= RedisShadowTable.TTL_FLAG_SECONDS;
                    }

                    if (keyIndex >= args.length) {
                        continue;
                    }

                    long value = ttlMillis;
                    if (withCurrent) {
                        value = System.currentTimeMillis() + value;
                    }
                    if (isSeconds) {
                        value /= 1000;
                    }
                    args[keyIndex] = RedisShadowTable.shadowTTL(args[keyIndex], value);
                }
                return null;
            });
        }

        if (specialExecuted.value() == null) {
            result = match(declaringClass, method, RedisShadowTable.KEY_TABLE, keyIndexes -> {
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
                    if (keyIndex >= args.length) {
                        continue;
                    }
                    args[keyIndex] = RedisShadowTable.shadow(args[keyIndex]);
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
        for (Map.Entry<Class<?>, Map<K, V>> classMapEntry : map.entrySet()) {
            if (declaringClass.isAssignableFrom(classMapEntry.getKey())) {
                Map<K, V> methodMap = classMapEntry.getValue();
                for (Map.Entry<K, V> methodMapEntry : methodMap.entrySet()) {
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
