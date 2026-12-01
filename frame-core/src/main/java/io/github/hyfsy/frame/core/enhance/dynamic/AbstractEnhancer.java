package io.github.hyfsy.frame.core.enhance.dynamic;

import java.lang.reflect.Constructor;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.enhance.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class AbstractEnhancer implements Enhancer {

    private final Map<Class<?>, EnhanceClass> constructorEnhanceClasses = new ConcurrentHashMap<>();
    private final Map<Class<?>, EnhanceClass> staticInitializerEnhanceClasses = new ConcurrentHashMap<>();
    protected SpecialMethodInterceptor specialMethodInterceptor = new SpecialMethodInterceptor();

    private final AtomicInteger enhanceIdGen = new AtomicInteger();
    // enhanceId -> enhance
    private final Map<Integer, Enhance> enhancedCache = new ConcurrentHashMap<>();

    @Override
    public EnhanceKey enhance(Enhance enhance) {
        // 解耦用户的引用
        enhance = copyEnhance(enhance);

        if (enhance == null) {
            return EmptyEnhanceKey.INSTANCE;
        }

        List<EnhanceClass> enhanceClasses = enhance.getEnhanceClasses();
        if (enhanceClasses == null || enhanceClasses.isEmpty()) {
            return EmptyEnhanceKey.INSTANCE;
        }

        boolean anySuccess = false;
        for (EnhanceClass enhanceClass : enhanceClasses) {
            if (enhanceClass == null) {
                continue;
            }
            anySuccess |= doEnhanceClass(enhanceClass);
        }

        if (!anySuccess) {
            return EmptyEnhanceKey.INSTANCE;
        }

        return createEnhanceKey(enhance);
    }

    // @Override
    private EnhanceKey enhance(EnhanceClass enhanceClass) {
        // 解耦用户的引用
        enhanceClass = copyEnhanceClass(enhanceClass);

        if (enhanceClass == null) {
            return EmptyEnhanceKey.INSTANCE;
        }

        boolean success = doEnhanceClass(enhanceClass);

        if (!success) {
            return EmptyEnhanceKey.INSTANCE;
        }

        updateSpecialEnhanceMethods(enhanceClass, false);

        return createEnhanceKey(new Enhance().addEnhanceClass(enhanceClass));
    }

    private EnhanceKey createEnhanceKey(Enhance enhance) {
        int enhanceId = enhanceIdGen.incrementAndGet();
        enhancedCache.put(enhanceId, enhance);
        return new EnhanceKey() {
            @Override
            public int getEnhanceId() {
                return enhanceId;
            }

            @Override
            public void unEnhance() {
                AbstractEnhancer.this.unEnhance(enhanceId);
            }
        };
    }

    private void unEnhance(int enhanceId) {
        Enhance enhance = enhancedCache.get(enhanceId);
        if (enhance != null) {
            unEnhance(enhance);
        }
    }

    private void unEnhance(Enhance enhance) {

        if (enhance == null) {
            return;
        }

        for (EnhanceClass enhanceClass : enhance.getEnhanceClasses()) {
            unEnhance(enhanceClass);
        }
    }

    private void unEnhance(EnhanceClass enhanceClass) {

        if (enhanceClass == null) {
            return;
        }

        doUnEnhanceClass(enhanceClass);

        updateSpecialEnhanceMethods(enhanceClass, true);
    }

    protected abstract boolean doEnhanceClass(EnhanceClass enhanceClass);

    protected abstract void doUnEnhanceClass(EnhanceClass enhanceClass);

    private Enhance copyEnhance(Enhance enhance) {
        if (enhance == null) {
            return null;
        }
        Enhance copied = new Enhance();
        for (EnhanceClass enhanceClass : enhance.getEnhanceClasses()) {
            copied.addEnhanceClass(copyEnhanceClass(enhanceClass));
        }
        return copied;
    }

    private EnhanceClass copyEnhanceClass(EnhanceClass enhanceClass) {
        if (enhanceClass == null) {
            return null;
        }
        EnhanceClass copied = new EnhanceClass(enhanceClass.getClassName());
        for (EnhanceMethod enhanceMethod : enhanceClass.getEnhanceMethods()) {
            copied.addEnhanceMethod(copyEnhanceMethod(enhanceMethod));
        }
        return copied;
    }

    private EnhanceMethod copyEnhanceMethod(EnhanceMethod enhanceMethod) {
        if (enhanceMethod == null) {
            return null;
        }
        EnhanceMethod copied = new EnhanceMethod();
        copied.setName(enhanceMethod.getName());
        if (enhanceMethod.getArgumentTypeNames() != null) {
            String[] argumentTypeNames = new String[enhanceMethod.getArgumentTypeNames().length];
            System.arraycopy(enhanceMethod.getArgumentTypeNames(), 0, argumentTypeNames, 0, enhanceMethod.getArgumentTypeNames().length);
            copied.setArgumentTypeNames(argumentTypeNames);
        }
        for (EnhanceBehavior enhanceBehavior : enhanceMethod.getEnhanceBehaviors()) {
            copied.addEnhanceBehavior(enhanceBehavior);
        }
        return copied;
    }

    private void updateSpecialEnhanceMethods(EnhanceClass enhanceClass, boolean remove) {
        List<EnhanceMethod> specialEnhanceMethods = filterSpecialEnhanceMethods(enhanceClass.getEnhanceMethods());
        List<EnhanceMethod> constructorEnhanceMethods = new ArrayList<>();
        List<EnhanceMethod> staticInitializerEnhanceMethods = new ArrayList<>();
        for (EnhanceMethod specialEnhanceMethod : specialEnhanceMethods) {
            if (specialEnhanceMethod.getName().equals(EnhanceMethod.CONSTRUCTOR)) {
                constructorEnhanceMethods.add(specialEnhanceMethod);
            }
            else if (specialEnhanceMethod.getName().equals(EnhanceMethod.STATIC_INITIALIZER)) {
                staticInitializerEnhanceMethods.add(specialEnhanceMethod);
            }
        }

        Class<?> enhanceClazz = Reflect.on(enhanceClass.getClassName()).type();

        if (constructorEnhanceMethods != null && !constructorEnhanceMethods.isEmpty() && !enhanceClazz.isInterface() /* 接口没有构造函数 */) {

            EnhanceClass constructorEnhanceClass = new EnhanceClass(enhanceClass.getClassName());
            this.constructorEnhanceClasses.compute(enhanceClazz, (key, value) -> {
                if (value == null) {
                    value = new EnhanceClass(enhanceClass.getClassName());
                    value.setEnhanceMethods(new CopyOnWriteArrayList<>());
                }
                return value;
            });
            constructorEnhanceClass = this.constructorEnhanceClasses.get(enhanceClazz);

            if (remove) {
                constructorEnhanceClass.getEnhanceMethods().removeAll(constructorEnhanceMethods);
            }
            else {
                constructorEnhanceClass.getEnhanceMethods().addAll(constructorEnhanceMethods);
            }
        }

        if (staticInitializerEnhanceMethods != null && !staticInitializerEnhanceMethods.isEmpty()) {
            EnhanceClass staticInitializerEnhanceClass = new EnhanceClass(enhanceClass.getClassName());
            this.staticInitializerEnhanceClasses.compute(enhanceClazz, (key, value) -> {
                if (value == null) {
                    value = new EnhanceClass(enhanceClass.getClassName());
                    value.setEnhanceMethods(new CopyOnWriteArrayList<>());
                }
                return value;
            });
            staticInitializerEnhanceClass = this.staticInitializerEnhanceClasses.get(enhanceClazz);

            if (remove) {
                staticInitializerEnhanceClass.getEnhanceMethods().removeAll(staticInitializerEnhanceMethods);
            }
            else {
                staticInitializerEnhanceClass.getEnhanceMethods().addAll(staticInitializerEnhanceMethods);
            }
        }

    }

    private static List<EnhanceMethod> filterSpecialEnhanceMethods(Collection<EnhanceMethod> enhanceMethods) {
        return enhanceMethods.stream()
                .filter(m -> m.getName().equals(EnhanceMethod.CONSTRUCTOR)
                        || m.getName().equals(EnhanceMethod.STATIC_INITIALIZER))
                .collect(Collectors.toList());
    }

    // not support
    protected class SpecialMethodInterceptor {

        private final Logger log = LoggerFactory.getLogger(SpecialMethodInterceptor.class);

        public void invokeStaticInitializer(Object bean, String beanName) {
            Set<Map.Entry<Class<?>, EnhanceClass>> staticInitializerEnhanceClassSet = new LinkedHashSet<>(staticInitializerEnhanceClasses.entrySet());
            for (Map.Entry<Class<?>, EnhanceClass> entry : staticInitializerEnhanceClassSet) {
                Class<?> enhanceClazz = entry.getKey();
                if (enhanceClazz.isAssignableFrom(bean.getClass())) {
                    StaticInitializerInvocation invocation = new StaticInitializerInvocation(bean.getClass());
                    List<EnhanceMethod> enhanceMethods = entry.getValue().getEnhanceMethods();
                    for (EnhanceMethod enhanceMethod : enhanceMethods) {
                        for (EnhanceBehavior enhanceBehavior : enhanceMethod.getEnhanceBehaviors()) {
                            try {
                                enhanceBehavior.invoke(invocation);
                            } catch (Throwable e) {
                                log.error("Failed to invoke enhance static initializer behavior, class: " + bean.getClass().getName()
                                        + ", behavior: " + enhanceBehavior.getClass().getName(), e);
                            }
                        }
                    }
                    // 只执行一次
                    staticInitializerEnhanceClasses.remove(enhanceClazz);
                }
            }
        }

        public Object invokeConstructor(Object bean, String beanName) {
            for (Map.Entry<Class<?>, EnhanceClass> entry : constructorEnhanceClasses.entrySet()) {
                Class<?> enhanceClazz = entry.getKey();
                if (enhanceClazz.isAssignableFrom(bean.getClass())) {
                    List<EnhanceMethod> enhanceMethods = entry.getValue().getEnhanceMethods();
                    for (EnhanceMethod enhanceMethod : enhanceMethods) {
                        for (EnhanceBehavior enhanceBehavior : enhanceMethod.getEnhanceBehaviors()) {
                            try {
                                ExperimentConstructorInvocation invocation = new ExperimentConstructorInvocation(bean);
                                bean = enhanceBehavior.invoke(invocation);
                            } catch (Throwable e) {
                                log.error("Failed to invoke enhance constructor behavior, class: " + bean.getClass().getName()
                                        + ", behavior: " + enhanceBehavior.getClass().getName(), e);
                            }
                        }
                    }
                }
            }
            return bean;
        }
    }

    protected static class Exec {

        private final Map<EnhanceMethod, EnhanceExecutor> explicitExecutors;
        private final Map<EnhanceMethod, EnhanceExecutor> implicitExecutors;

        private Exec(Map<EnhanceMethod, EnhanceExecutor> explicitExecutors, Map<EnhanceMethod, EnhanceExecutor> implicitExecutors) {
            this.explicitExecutors = explicitExecutors;
            this.implicitExecutors = implicitExecutors;
        }

        public static Exec build(List<EnhanceMethod> enhanceMethods) {
            return build(enhanceMethods, null);
        }

        public static Exec build(List<EnhanceMethod> enhanceMethods, Comparator<EnhanceBehavior> enhanceBehaviorSorter) {

            List<EnhanceMethod> implicitMethods = new ArrayList<>();
            List<EnhanceMethod> explicitMethods = new ArrayList<>();
            for (EnhanceMethod enhanceMethod : enhanceMethods) {
                if (enhanceMethod.getArgumentTypeNames() == null) {
                    implicitMethods.add(enhanceMethod);
                }
                else {
                    explicitMethods.add(enhanceMethod);
                }
            }

            Map<EnhanceMethod, List<EnhanceBehavior>> implicitAggregateMethods = aggregate(implicitMethods);
            Map<EnhanceMethod, List<EnhanceBehavior>> explicitAggregateMethods = aggregate(explicitMethods);
            filterNonExecEnhanceMethods(implicitAggregateMethods);
            filterNonExecEnhanceMethods(explicitAggregateMethods);
            merge(implicitAggregateMethods, explicitAggregateMethods);
            implicitAggregateMethods.values().forEach(l -> l.sort(enhanceBehaviorSorter));
            explicitAggregateMethods.values().forEach(l -> l.sort(enhanceBehaviorSorter));
            Map<EnhanceMethod, EnhanceExecutor> explicitExecutors = buildEnhanceExecutors(explicitAggregateMethods);
            Map<EnhanceMethod, EnhanceExecutor> implicitExecutors = buildEnhanceExecutors(implicitAggregateMethods);
            return new Exec(explicitExecutors, implicitExecutors);
        }

        public Object execute(Invocation invocation) throws Throwable {
            return execute(invocation, invocation::invoke);
        }

        public Object execute(Invocation invocation, Call<Object> next) throws Throwable {
            Behavior method = invocation.getBehavior();
            EnhanceExecutor enhanceExecutor = findEnhanceExecutor(method);
            if (enhanceExecutor == null) {
                return next.call();
            }
            return enhanceExecutor.execute(invocation);
        }

        private static void filterNonExecEnhanceMethods(Map<EnhanceMethod, List<EnhanceBehavior>> aggregateMethods) {
            List<EnhanceMethod> nonExecEnhanceMethods = filterSpecialEnhanceMethods(aggregateMethods.keySet());
            for (EnhanceMethod nonExecEnhanceMethod : nonExecEnhanceMethods) {
                aggregateMethods.remove(nonExecEnhanceMethod);
            }
        }

        private static Map<EnhanceMethod, List<EnhanceBehavior>> aggregate(List<EnhanceMethod> enhanceMethods) {
            Map<EnhanceMethod, List<EnhanceBehavior>> aggregatedEnhanceMethodMap = new LinkedHashMap<>();
            for (EnhanceMethod enhanceMethod : enhanceMethods) {
                List<EnhanceBehavior> aggregatedEnhanceBehaviors = aggregatedEnhanceMethodMap.get(enhanceMethod);
                if (aggregatedEnhanceBehaviors == null) {
                    aggregatedEnhanceBehaviors = new ArrayList<>();
                    EnhanceMethod aggregatedEnhanceMethod = new EnhanceMethod();
                    aggregatedEnhanceMethod.setName(enhanceMethod.getName());
                    aggregatedEnhanceMethod.setArgumentTypeNames(enhanceMethod.getArgumentTypeNames());
                    aggregatedEnhanceMethodMap.put(aggregatedEnhanceMethod, aggregatedEnhanceBehaviors);
                }
                aggregatedEnhanceBehaviors.addAll(enhanceMethod.getEnhanceBehaviors());
            }
            return aggregatedEnhanceMethodMap;
        }

        private static void merge(Map<EnhanceMethod, List<EnhanceBehavior>> source, Map<EnhanceMethod, List<EnhanceBehavior>> target) {
            for (Map.Entry<EnhanceMethod, List<EnhanceBehavior>> sourceEntry : source.entrySet()) {
                String name = sourceEntry.getKey().getName();
                for (Map.Entry<EnhanceMethod, List<EnhanceBehavior>> targetEntry : target.entrySet()) {
                    if (targetEntry.getKey().getName().equals(name)) {
                        targetEntry.getValue().addAll(sourceEntry.getValue());
                    }
                }
            }
        }

        private static Map<EnhanceMethod, EnhanceExecutor> buildEnhanceExecutors(Map<EnhanceMethod, List<EnhanceBehavior>> aggregateMethods) {
            Map<EnhanceMethod, EnhanceExecutor> executors = new LinkedHashMap<>();
            for (Map.Entry<EnhanceMethod, List<EnhanceBehavior>> entry : aggregateMethods.entrySet()) {
                executors.put(entry.getKey(), buildEnhanceExecutor(entry.getValue()));
            }
            return executors;
        }

        private static EnhanceExecutor buildEnhanceExecutor(List<EnhanceBehavior> enhanceBehaviors) {

            EnhanceExecutor enhanceExecutor = new ResultEnhanceExecutor();

            for (EnhanceBehavior enhanceBehavior : enhanceBehaviors) {
                enhanceExecutor = new BehaviorEnhanceExecutor(enhanceExecutor, enhanceBehavior);
            }

            return enhanceExecutor;
        }

        private EnhanceExecutor findEnhanceExecutor(Behavior method) {
            if (explicitExecutors != null) {
                for (Map.Entry<EnhanceMethod, EnhanceExecutor> entry : explicitExecutors.entrySet()) {
                    EnhanceMethod enhanceMethod = entry.getKey();
                    if (matchMethod(method, enhanceMethod)) {
                        return entry.getValue();
                    }
                }
            }
            if (implicitExecutors != null) {
                for (Map.Entry<EnhanceMethod, EnhanceExecutor> entry : implicitExecutors.entrySet()) {
                    EnhanceMethod enhanceMethod = entry.getKey();
                    if (matchMethod(method, enhanceMethod)) {
                        return entry.getValue();
                    }
                }
            }
            return null;
        }

        private boolean matchMethod(Behavior method, EnhanceMethod enhanceMethod) {
            if (!method.getName().equals(enhanceMethod.getName())) {
                return false;
            }
            if (enhanceMethod.getArgumentTypeNames() == null) {
                return true;
            }
            if (method.getParameterTypes().length != enhanceMethod.getArgumentTypeNames().length) {
                return false;
            }
            String[] argumentTypeNames = enhanceMethod.getArgumentTypeNames();
            Class<?>[] parameterTypes = method.getParameterTypes();
            for (int i = 0; i < parameterTypes.length; i++) {
                if (!parameterTypes[i].getName().equals(argumentTypeNames[i])) {
                    return false;
                }
            }
            return true;
        }
    }


    private interface EnhanceExecutor {
        Object execute(Invocation invocation) throws Throwable;
    }

    private static class DefaultEnhanceExecutor implements EnhanceExecutor {

        private final EnhanceExecutor next;

        public DefaultEnhanceExecutor(EnhanceExecutor next) {
            this.next = next;
        }

        @Override
        public Object execute(Invocation invocation) throws Throwable {
            return doExecute(invocation);
        }

        protected Object doExecute(Invocation invocation) throws Throwable {
            if (next != null) {
                return next.execute(invocation);
            }
            return null;
        }
    }

    private static class ResultEnhanceExecutor extends DefaultEnhanceExecutor {

        public ResultEnhanceExecutor() {
            super(null);
        }

        @Override
        public Object execute(Invocation invocation) throws Throwable {
            return invocation.invoke();
        }
    }

    private static class BehaviorEnhanceExecutor extends DefaultEnhanceExecutor {

        private final EnhanceBehavior enhanceBehavior;

        public BehaviorEnhanceExecutor(EnhanceExecutor next, EnhanceBehavior enhanceBehavior) {
            super(next);
            this.enhanceBehavior = enhanceBehavior;
        }

        @Override
        public Object execute(Invocation invocation) throws Throwable {
            return enhanceBehavior.invoke(new DynamicInvocation(invocation, () -> super.execute(invocation)));
        }
    }

    private interface Invoker<T> {
        public T invoke() throws Throwable;
    }

    private static class DynamicInvocation implements Invocation {
        private final Invocation invocation;
        private final Invoker<Object> invoker;

        public DynamicInvocation(Invocation invocation, Invoker<Object> invoker) {
            this.invocation = invocation;
            this.invoker = invoker;
        }

        @Override
        public Object invoke() throws Throwable {
            return invoker.invoke();
        }

        @Override
        public Object getTarget() {
            return invocation.getTarget();
        }

        @Override
        public Behavior getBehavior() {
            return invocation.getBehavior();
        }

        @Override
        public Object[] getArgs() {
            return invocation.getArgs();
        }
    }

    @FunctionalInterface
    public static interface Call<T> {
        T call() throws Throwable;
    }

    private static class StaticInitializerInvocation implements Invocation {

        private static final Object[] ARGS = new Object[0];

        private final Class<?> clazz;
        private final Behavior behavior;

        public StaticInitializerInvocation(Class<?> clazz) {
            this.clazz = clazz;
            this.behavior = new StaticInitializerBehavior(clazz);
        }

        @Override
        public Object invoke() throws Throwable {
            return clazz;
        }

        @Override
        public Object getTarget() {
            return clazz;
        }

        @Override
        public Behavior getBehavior() {
            return behavior;
        }

        @Override
        public Object[] getArgs() {
            return ARGS;
        }
    }

    private static class ConstructorInvocation implements Invocation {

        private final Constructor<?> constructor;
        private final Object[] args;
        private final Behavior behavior;

        public ConstructorInvocation(Constructor<?> constructor, Object... args) {
            this.constructor = constructor;
            this.args = args;
            this.behavior = new ConstructorBehavior(constructor);
        }

        @Override
        public Object invoke() throws Throwable {
            return constructor.newInstance(args);
        }

        @Override
        public Object getTarget() {
            return constructor;
        }

        @Override
        public Behavior getBehavior() {
            return behavior;
        }

        @Override
        public Object[] getArgs() {
            return args;
        }
    }

    private static class ExperimentConstructorInvocation implements Invocation {

        private final Object bean;
        private final Behavior behavior;

        public ExperimentConstructorInvocation(Object bean) {
            this.bean = bean;
            this.behavior = new ExperimentConstructorBehavior(bean);
        }

        @Override
        public Object invoke() throws Throwable {
            return bean;
        }

        @Override
        public Object getTarget() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Behavior getBehavior() {
            return behavior;
        }

        @Override
        public Object[] getArgs() {
            throw new UnsupportedOperationException();
        }
    }
}
