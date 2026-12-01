package io.github.hyfsy.frame.core.enhance.dynamic;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.concurrent.CopyOnWriteArrayList;

import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.enhance.MethodBehavior;

public abstract class AbstractDynamicEnhancer extends AbstractEnhancer {

    // className -> advice
    private final Map<String, MethodAdvice> methodAdvices = new ConcurrentHashMap<>();
    private final Set<Object> objectCache = new ConcurrentSkipListSet<>();
    // private final Set<EnhanceClass> enhanceClasses = new ConcurrentSkipListSet<>();

    @Override
    protected boolean doEnhanceClass(EnhanceClass enhanceClass) {
        if (!Reflect.on(enhanceClass.getClassName()).exist()) {
            return false;
        }
        // enhanceClasses.add(enhanceClass);

        MethodAdvice methodAdvice = methodAdvices.get(enhanceClass.getClassName());
        if (methodAdvice == null) {
            synchronized (methodAdvices) {
                methodAdvice = methodAdvices.get(enhanceClass.getClassName());
                if (methodAdvice == null) {
                    methodAdvice = new MethodAdvice();
                    methodAdvices.put(enhanceClass.getClassName(), methodAdvice);
                }
            }
        }

        methodAdvice.addEnhanceMethods(enhanceClass.getEnhanceMethods());
        methodAdvice.refresh();

        for (Object o : objectCache) {
            if (Reflect.on(enhanceClass.getClassName()).type().isAssignableFrom(o.getClass())) {
                if (o instanceof Enhanced) {
                    Enhanced enhanced = (Enhanced) o;
                    // 会重复添加，内部去重
                    enhanced.addAdvice(methodAdvice);
                }
            }
        }

        return true;
    }

    @Override
    protected void doUnEnhanceClass(EnhanceClass enhanceClass) {

        // enhanceClasses.remove(enhanceClass);

        MethodAdvice methodAdvice = methodAdvices.get(enhanceClass.getClassName());
        if (methodAdvice == null) {
            return;
        }
        methodAdvice.removeEnhanceMethods(enhanceClass.getEnhanceMethods());
        methodAdvice.refresh();

        // 删除情况不需要考虑变更所有对象，advice内部去除即可
        // for (Object o : objectCache) {
        //     if (Reflect.on(enhanceClass.getClassName()).type().isAssignableFrom(o.getClass())) {
        //         if (o instanceof Enhanced) {
        //             Enhanced enhanced = (Enhanced) o;
        //             enhanced.removeMethodInterceptor(methodAdvice);
        //         }
        //     }
        // }
    }

    protected abstract <T> T createEnhancedObject(T target, Object hint);

    protected <T> T enhanceInstance(T target, Object hint) {

        if (target instanceof Enhanced) {
            return target;
        }

        T enhancedObject = createEnhancedObject(target, hint);

        objectCache.add(enhancedObject);

        Class<?> enhancedClass = enhancedObject.getClass();
        if (enhancedObject instanceof Enhanced) {
            Enhanced enhanced = (Enhanced) enhancedObject;
            for (Map.Entry<String, MethodAdvice> entry : methodAdvices.entrySet()) {
                String key = entry.getKey();
                Class<?> type = Reflect.on(key).type();
                if (type.isAssignableFrom(enhancedClass)) {
                    MethodAdvice methodAdvice = entry.getValue();
                    enhanced.addAdvice(methodAdvice);
                }
            }
        }

        return enhancedObject;
    }

    public static class EnhancedConfig implements Enhanced {

        private final List<Advice> methodAdvices = new CopyOnWriteArrayList<>();

        @Override
        public void addAdvice(Advice advice) {
            // concurrent暂不考虑
            if (!methodAdvices.contains(advice)) {
                methodAdvices.add(advice);
            }
        }

        @Override
        public void removeAdvice(Advice advice) {
            methodAdvices.remove(advice);
        }

        protected Object invoke(Invocation invocation) throws Throwable {

            // Enhanced接口
            if (invocation.getBehavior().getDeclaringClass().isInterface()
                    && invocation.getBehavior().getDeclaringClass().isAssignableFrom(Enhanced.class)) {
                return invocation.getBehavior().invoke(this, invocation.getArgs());
            }

            return new AdviceChainManager(methodAdvices).execute(invocation);
        }
    }

    protected interface Enhanced {
        void addAdvice(Advice advice);
        void removeAdvice(Advice advice);
    }

    protected interface Advice {

        Object execute(Invocation invocation, AdviceChain chain) throws Throwable;

    }

    protected interface AdviceChain {
        Object execute(Invocation invocation) throws Throwable;
    }

    private static class VirtualFilterChain implements AdviceChain {

        private final List<Advice> filters;
        private int pos;

        public VirtualFilterChain(List<Advice> filters) {
            this.filters = filters;
        }

        @Override
        public Object execute(Invocation invocation) throws Throwable {
            if (this.pos != this.filters.size()) {
                this.pos++;
                Advice nextFilter = this.filters.get(this.pos - 1);
                return nextFilter.execute(invocation, this);
            }
            return invocation.invoke();
        }
    }

    private static class AdviceChainManager implements AdviceChain {

        private final List<Advice> filters;

        public AdviceChainManager(List<Advice> filters) {
            this.filters = filters;
        }

        @Override
        public Object execute(Invocation invocation) throws Throwable {
            return new VirtualFilterChain(filters).execute(invocation);
        }
    }


    private static class MethodAdvice implements Advice {

        private final List<EnhanceMethod> enhanceMethods = new CopyOnWriteArrayList<>();
        private Exec exec;

        public void addEnhanceMethod(EnhanceMethod enhanceMethod) {
            this.enhanceMethods.add(enhanceMethod);
        }
        public void removeEnhanceMethod(EnhanceMethod enhanceMethod) {
            this.enhanceMethods.remove(enhanceMethod);
        }
        public void addEnhanceMethods(List<EnhanceMethod> enhanceMethods) {
            this.enhanceMethods.addAll(enhanceMethods);
        }
        public void removeEnhanceMethods(List<EnhanceMethod> enhanceMethods) {
            this.enhanceMethods.removeAll(enhanceMethods);
        }

        public void refresh() {
            this.exec = Exec.build(this.enhanceMethods);
        }

        public Object execute(Invocation invocation) throws Throwable {
            return exec.execute(invocation);
        }

        @Override
        public Object execute(Invocation invocation, AdviceChain chain) throws Throwable {
            return exec.execute(invocation, () -> chain.execute(invocation));
        }
    }

    protected static class DynamicInvocation implements Invocation {

        protected Object target;
        protected Method method;
        protected Object[] args;

        public DynamicInvocation(Object target, Method method, Object[] args) {
            this.target = target;
            this.method = method;
            this.args = args;
        }

        @Override
        public Object invoke() throws Throwable {
            return method.invoke(target, args);
        }

        @Override
        public Object getTarget() {
            return target;
        }

        @Override
        public Behavior getBehavior() {
            return new MethodBehavior(method);
        }

        @Override
        public Object[] getArgs() {
            return args;
        }
    }

    protected static class IntroductionDynamicInvocation extends DynamicInvocation {

        protected Introduction<?>[] introductions;

        public IntroductionDynamicInvocation(Object target, Method method, Object[] args, Introduction<?>[] introductions) {
            super(target, method, args);
            this.introductions = introductions;
        }

        @Override
        public Object invoke() throws Throwable {
            Class<?> declaringClass = method.getDeclaringClass();
            for (Introduction<?> introduction : introductions) {
                if (declaringClass == introduction.getIntroductionInterface()) {
                    return introduction.getEnhanceBehavior().invoke(new IntroductionInvocation(target, method, args));
                }
            }
            return super.invoke();
        }
    }

    protected static class IntroductionInvocation extends DynamicInvocation {

        public IntroductionInvocation(Object target, Method method, Object[] args) {
            super(target, method, args);
        }

        @Override
        public Object invoke() throws Throwable {
            throw new UnsupportedOperationException();
        }
    }

}
