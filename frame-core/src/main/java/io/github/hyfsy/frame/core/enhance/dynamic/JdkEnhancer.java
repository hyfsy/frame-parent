package io.github.hyfsy.frame.core.enhance.dynamic;

import io.github.hyfsy.frame.common.enhance.*;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;

public class JdkEnhancer extends AbstractDynamicEnhancer {

    private static final JdkEnhancer GLOBAL_INSTANCE = new JdkEnhancer();

    public static JdkEnhancer getInstance() {
        return GLOBAL_INSTANCE;
    }

    public static <T> T enhance(T target, Introduction<?>... newInterfaces) {
        return getInstance().enhanceInstance(target, newInterfaces);
    }

    @Override
    protected <T> T createEnhancedObject(T target, Object hint) {

        Class<?> targetClass = target.getClass();

        // 只拿第一层级的
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        Class<?> tempClass = targetClass;
        while (tempClass != null && tempClass != Object.class) {
            interfaces.addAll(Arrays.asList(tempClass.getInterfaces()));
            tempClass = tempClass.getSuperclass();
        }
        Introduction<?>[] introductions = (Introduction<?>[]) hint;
        for (Introduction<?> introduction : introductions) {
            interfaces.add(introduction.getIntroductionInterface());
        }
        // interfaces.addAll(Arrays.asList(introductions));
        interfaces.add(Enhanced.class); // 内置

        EnhanceInvocationHandler enhanceInvocationHandler = new EnhanceInvocationHandler(target, introductions);
        Object proxied = Proxy.newProxyInstance(targetClass.getClassLoader(), interfaces.toArray(new Class[0]), enhanceInvocationHandler);
        return (T) proxied;
    }

    private static class EnhanceInvocationHandler extends EnhancedConfig implements InvocationHandler {

        private final Object target;
        private final Introduction<?>[] introductions;

        public EnhanceInvocationHandler(Object target, Introduction<?>[] introductions) {
            this.target = target;
            this.introductions = introductions;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            Invocation invocation = new IntroductionDynamicInvocation(target, method, args, introductions);
            return invoke(invocation);
        }
    }

}
