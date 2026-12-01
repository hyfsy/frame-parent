package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute;

import java.lang.reflect.Method;

public interface ShadowExecutor {
    public ShadowResult shadow(Object target, Method method, String command, byte[][] commandArgs);
}
