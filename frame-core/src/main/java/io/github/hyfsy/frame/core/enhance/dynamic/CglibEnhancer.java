package io.github.hyfsy.frame.core.enhance.dynamic;

import net.sf.cglib.core.DefaultNamingPolicy;
import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CglibEnhancer extends AbstractDynamicEnhancer {

    private static final CglibEnhancer GLOBAL_INSTANCE = new CglibEnhancer();

    public static CglibEnhancer getInstance() {
        return GLOBAL_INSTANCE;
    }

    public static <T> T enhance(T target, Introduction<?>... newInterfaces) {
        return getInstance().enhanceInstance(target, newInterfaces);
    }

    @Override
    protected <T> T createEnhancedObject(T target, Object hint) {

        Class<?> superClass = target.getClass();
        List<Class<?>> interfaces = new ArrayList<>();
        if (Enhanced.class.isAssignableFrom(superClass)) {
            interfaces.addAll(Arrays.asList(superClass.getInterfaces()));
        }
        Introduction<?>[] introductions = (Introduction<?>[]) hint;
        for (Introduction<?> introduction : introductions) {
            interfaces.add(introduction.getIntroductionInterface());
        }
        interfaces.add(Enhanced.class);

        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(superClass);
        enhancer.setInterfaces(interfaces.toArray(new Class<?>[0]));
        // enhancer.setInterceptDuringConstruction(true);
        enhancer.setNamingPolicy(EnhancedNamingPolicy.INSTANCE);
        enhancer.setCallback(new EnhancedMethodInterceptor(target, introductions));
        return (T) enhancer.create();
    }

    private static class EnhancedMethodInterceptor extends EnhancedConfig implements MethodInterceptor {

        private final Object target;
        private final Introduction<?>[] introductions;

        public EnhancedMethodInterceptor(Object target, Introduction<?>[] introductions) {
            this.target = target;
            this.introductions = introductions;
        }

        @Override
        public Object intercept(Object proxy, Method method, Object[] args, MethodProxy methodProxy) throws Throwable {
            CglibInvocation invocation = new CglibInvocation(target, method, args, introductions, methodProxy);
            return invoke(invocation);
        }
    }

    private static class CglibInvocation extends IntroductionDynamicInvocation {

        private final MethodProxy methodProxy;

        public CglibInvocation(Object target, Method method, Object[] args, Introduction<?>[] introductions, MethodProxy methodProxy) {
            super(target, method, args, introductions);
            this.methodProxy = methodProxy;
        }

        @Override
        public Object invoke() throws Throwable {
            Class<?> declaringClass = method.getDeclaringClass();
            for (Introduction<?> introduction : introductions) {
                if (declaringClass == introduction.getIntroductionInterface()) {
                    return introduction.getEnhanceBehavior().invoke(new IntroductionInvocation(target, method, args));
                }
            }
            return methodProxy.invoke(target, args);
        }

    }

    private static class EnhancedNamingPolicy extends DefaultNamingPolicy {

        public static final EnhancedNamingPolicy INSTANCE = new EnhancedNamingPolicy();

        @Override
        protected String getTag() {
            // return "ByEnhanced"; // 兼容各种类库，此处不使用自定义tag
            return super.getTag();
        }

    }
}
