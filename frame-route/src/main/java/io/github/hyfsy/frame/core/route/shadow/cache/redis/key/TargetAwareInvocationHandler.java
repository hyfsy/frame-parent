package io.github.hyfsy.frame.core.route.shadow.cache.redis.key;

import java.lang.reflect.Method;

public interface TargetAwareInvocationHandler {

    // @Override
    //  extends InvocationHandler
    // default Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
    //     return invoke(proxy, method, args, null);
    // }

    public Object invoke(Object proxy, Method method, Object[] args, Object target)
            throws Throwable;
}
