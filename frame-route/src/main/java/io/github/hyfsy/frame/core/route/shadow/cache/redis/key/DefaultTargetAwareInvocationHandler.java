package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import java.lang.reflect.Method;

public class DefaultTargetAwareInvocationHandler implements TargetAwareInvocationHandler {
    @Override
    public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
        return method.invoke(target, args);
    }
}
