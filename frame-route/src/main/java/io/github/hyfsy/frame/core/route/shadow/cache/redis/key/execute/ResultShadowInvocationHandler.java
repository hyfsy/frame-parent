
package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.DefaultTargetAwareInvocationHandler;
import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.RedisShadowTable;

import java.lang.reflect.Method;

public class ResultShadowInvocationHandler extends DefaultTargetAwareInvocationHandler {

    public static final ResultShadowInvocationHandler INSTANCE = new ResultShadowInvocationHandler();

    @Override
    public Object invoke(Object proxy, Method method, Object[] args, Object target) throws Throwable {
        Object result = super.invoke(proxy, method, args, target);
        result = RedisShadowTable.shadow(result);
        return result;
    }
}
