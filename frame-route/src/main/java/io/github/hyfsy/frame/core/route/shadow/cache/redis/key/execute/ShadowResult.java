package io.github.hyfsy.frame.core.route.shadow.cache.redis.key.execute;

import io.github.hyfsy.frame.core.route.shadow.cache.redis.key.TargetAwareInvocationHandler;

import java.lang.reflect.Method;

public class ShadowResult {
    private byte[][] commandArgs;
    private TargetAwareInvocationHandler resultShadowFunction;

    public ShadowResult(byte[][] commandArgs) {
        this(commandArgs, null);
    }

    public ShadowResult(byte[][] commandArgs, TargetAwareInvocationHandler resultShadowFunction) {
        this.commandArgs = commandArgs;
        this.resultShadowFunction = resultShadowFunction;
    }

    public byte[][] getCommandArgs() {
        return commandArgs;
    }

    public Object get(Object proxy, Method method, Object[] args, Object target) throws Throwable {
        if (resultShadowFunction == null) {
            return method.invoke(target, args);
        }
        return resultShadowFunction.invoke(proxy, method, args, target);
    }
}