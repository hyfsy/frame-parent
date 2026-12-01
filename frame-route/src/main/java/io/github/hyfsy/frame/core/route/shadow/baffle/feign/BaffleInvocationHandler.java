
package io.github.hyfsy.frame.core.route.shadow.baffle.feign;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.route.shadow.baffle.*;
import feign.InvocationHandlerFactory;
import org.springframework.beans.factory.BeanFactory;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.Map;

public class BaffleInvocationHandler implements InvocationHandler {

    private final Object target;
    private final BeanFactory beanFactory;
    private BaffleConfigs baffleConfigs;

    private static BaffleStrategy baffleStrategy = new DefaultBaffleStrategy();

    public BaffleInvocationHandler(Object target, BeanFactory beanFactory) {
        this.target = target;
        this.beanFactory = beanFactory;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        BaffleConfigs baffleConfigs = detectBaffleConfigs();
        if (!baffleConfigs.isEnabled()) {
            return method.invoke(target, args);
        }
        ClassLoader classLoader = target.getClass().getClassLoader();
        String className = method.getDeclaringClass().getName();
        String methodName = method.getName();
        Type returnType = getReturnType(target, method);

        BaffleConfig baffleConfig = BaffleUtils.getConfigByRPC(baffleConfigs, className, methodName);

        BaffleStrategy.BaffleArgs baffleArgs = BaffleStrategy.BaffleArgs.create(returnType, classLoader)
            .addArgument(BaffleStrategy.BaffleArgs.Key.CLASS, className)
            .addArgument(BaffleStrategy.BaffleArgs.Key.METHOD, methodName)
            .addArgument(BaffleStrategy.BaffleArgs.Key.ARGS, args)
            .addArgument(BaffleStrategy.BaffleArgs.Key.URL, className + "#" + methodName)
            .addArgument("target", target)
            .addArgument("proxy", proxy)
            .addArgument(BaffleStrategy.BaffleArgs.Key.IS_INTERFACE, true)
            .addArgument(BaffleStrategy.BaffleArgs.Key.LOGGER, Loggers.MOCK)
            ;
        BaffleStrategy.BaffleResult result = baffleStrategy.process(baffleConfig, baffleArgs);
        if (result != BaffleStrategy.BaffleResult.CONTINUE) {
            return result.get();
        }
        return method.invoke(target, args);
    }

    private BaffleConfigs detectBaffleConfigs() {
        if (this.baffleConfigs == null) {
            this.baffleConfigs = beanFactory.getBean(BaffleConfigs.class);
        }
        return this.baffleConfigs;
    }

    private Type getReturnType(Object target, Method method) {
        InvocationHandler invocationHandler = null;
        try {
            invocationHandler = Proxy.getInvocationHandler(target);
        } catch (IllegalArgumentException e) {
            return method.getReturnType();
        }
        // caching FeignCachingInvocationHandlerFactory
        if (Reflect.on(invocationHandler).existField("delegateHandler")) {
            invocationHandler = Reflect.on(invocationHandler).get("delegateHandler");
        }
        Map<Method, InvocationHandlerFactory.MethodHandler> dispatch = Reflect.on(invocationHandler).getRSilence("dispatch").get();
        if (dispatch != null) {
            InvocationHandlerFactory.MethodHandler methodHandler = dispatch.get(method);
            Type returnType = Reflect.on(methodHandler).getRSilence("metadata").getSilence("returnType");
            if (returnType != null) {
                return returnType;
            }
        }
        return method.getReturnType();
    }
}
