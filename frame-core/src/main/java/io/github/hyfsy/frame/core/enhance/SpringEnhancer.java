
package io.github.hyfsy.frame.core.enhance;

import io.github.hyfsy.frame.common.enhance.*;
import io.github.hyfsy.frame.common.reflect.Reflect;
import io.github.hyfsy.frame.core.Loggers;
import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.slf4j.Logger;
import org.springframework.aop.*;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.framework.autoproxy.AbstractAutoProxyCreator;
import org.springframework.aop.framework.autoproxy.BeanNameAutoProxyCreator;
import org.springframework.aop.support.AopUtils;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.support.AbstractBeanFactory;
import org.springframework.beans.factory.support.DefaultSingletonBeanRegistry;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class SpringEnhancer implements ApplicationContextAware, InitializingBean, Enhancer {

    private static final Logger LOG = Loggers.CORE;

    private final EnhanceBeanPostProcessor enhanceBeanPostProcessor = new EnhanceBeanPostProcessor();

    private final Map<Class<?>, EnhanceClass> constructorEnhanceClasses = new ConcurrentHashMap<>();
    private final Map<Class<?>, EnhanceClass> staticInitializerEnhanceClasses = new ConcurrentHashMap<>();

    private final AtomicInteger enhanceIdGen = new AtomicInteger();
    // enhanceId -> enhance
    private final Map<Integer, Enhance> enhancedCache = new ConcurrentHashMap<>();

    private List<Enhance> enhances = new ArrayList<>();
    private List<EnhanceClass> enhanceClasses = new ArrayList<>();

    private final EnhanceListeners enhanceListeners = new EnhanceListeners();

    private ApplicationContext context;

    public SpringEnhancer() {
    }

    public SpringEnhancer(List<Enhance> enhances, List<EnhanceClass> enhanceClasses, List<EnhanceListener> enhanceListeners) {
        if (enhances != null) {
            this.enhances = enhances;
        }
        if (enhanceClasses != null) {
            this.enhanceClasses = enhanceClasses;
        }
        if (enhanceListeners != null) {
            this.enhanceListeners.addEnhanceListeners(enhanceListeners);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;

        AutowireCapableBeanFactory factory = context.getAutowireCapableBeanFactory();
        if (factory instanceof AbstractBeanFactory) {
            AbstractBeanFactory registry = (AbstractBeanFactory)factory;
            registry.getBeanPostProcessors().remove(enhanceBeanPostProcessor);
            registry.getBeanPostProcessors().add(0, enhanceBeanPostProcessor);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        for (Enhance enhance : enhances) {
            enhance(enhance);
        }
        for (EnhanceClass enhanceClass : enhanceClasses) {
            enhance(enhanceClass);
        }
    }

    @Override
    public EnhanceKey enhance(Enhance enhance) {

        enhanceListeners.onEnhance(enhance);

        // 解耦用户的引用
        enhance = copyEnhance(enhance);

        if (enhance == null) {
            return EmptyEnhanceKey.INSTANCE;
        }

        List<EnhanceClass> enhanceClasses = enhance.getEnhanceClasses();
        if (CollectionUtils.isEmpty(enhanceClasses)) {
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

        enhanceListeners.onEnhanced(enhance);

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
                SpringEnhancer.this.unEnhance(enhanceId);
            }
        };
    }

    private boolean doEnhanceClass(EnhanceClass enhanceClass) {
        if (enhanceClass == null) {
            return false;
        }

        if (!Reflect.exist(enhanceClass.getClassName())) {
            LOG.debug("Failed to enhance not existed class: {}, ignored", enhanceClass.getClassName());
            return false;
        }

        Class<?> klass = Reflect.on(enhanceClass.getClassName()).get();

        AutowireCapableBeanFactory factory = context.getAutowireCapableBeanFactory();
        if (!(factory instanceof DefaultSingletonBeanRegistry)) {
            LOG.warn("BeanFactory not a DefaultSingletonBeanRegistry instance, type: {}",
                    factory.getClass().getName());
            return false;
        }
        if (!(factory instanceof AbstractBeanFactory)) {
            LOG.warn("BeanFactory not a ConfigurableBeanFactory instance, type: {}", factory.getClass().getName());
            return false;
        }

        updateSpecialEnhanceMethods(enhanceClass, false);

        DefaultSingletonBeanRegistry registry = (DefaultSingletonBeanRegistry)factory;

        // 注册拦截器
        String advisorName = getAdvisorName(enhanceClass);
        EnhanceInterceptorAdvisor advisor = null;
        if (context.containsBean(advisorName)) {
            // LOG.warn("SimpleAopPlugin {} already enabled", enhanceClass.getClassName());
            advisor = (EnhanceInterceptorAdvisor)context.getBean(advisorName);
            advisor.addEnhanceMethods(enhanceClass.getEnhanceMethods());
            // TODO 频繁？
            advisor.refresh();
        } else {
            advisor = new EnhanceInterceptorAdvisor(enhanceClass.getClassName());
            advisor.addEnhanceMethods(enhanceClass.getEnhanceMethods());
            advisor.refresh();
            BeanTypeAutoProxyCreator creator = new BeanTypeAutoProxyCreator();
            ClassLoader bcl = ((AbstractBeanFactory)factory).getBeanClassLoader();
            if (bcl != null) {
                creator.setBeanClassLoader(bcl);
            }
            creator.setBeanFactory(factory);
            creator.setBeanType(klass);
            String[] beanNamesForType = context.getBeanNamesForType(klass);
            creator.setInterceptorNames(advisorName);
            creator.setOrder(Ordered.LOWEST_PRECEDENCE);
            creator.setProxyTargetClass(true);

            // 下面添加处理器前，先对已有的进行处理，有bug先忽略
            // for (String name : beanNamesForType) {
            //     Object bean = factory.getBean(name);
            //     if (bean instanceof Advised) {
            //         Advised advised = (Advised)bean;
            //         if (!advised.isFrozen()) {
            //             // boolean needAdd = true;
            //             for (Advisor advisor1 : advised.getAdvisors()) {
            //                 if (advisor1 instanceof EnhanceInterceptorAdvisor) {
            //                     EnhanceInterceptorAdvisor enhanceInterceptorAdvisor =
            //                             (EnhanceInterceptorAdvisor)advisor1;
            //                     if (enhanceInterceptorAdvisor.getName().equals(advisor.getName())) {
            //                         // advised.removeAdvisor(advisor1);
            //                         // needAdd = false;
            //                         // LOG.debug("Enhance class {} re-proxy bean: {}", enhanceClass.getClassName(), name);
            //                         break;
            //                     }
            //                 }
            //             }
            //             // if (needAdd) {
            //             //     advised.addAdvisor(advisor);
            //             //     LOG.debug("Enhance class {} re-proxy bean: {}", enhanceClass.getClassName(), name);
            //             // }
            //         }
            //     }
            // }

            registry.registerSingleton(advisorName, advisor);
            String creatorName = getCreatorName(enhanceClass);
            registry.registerSingleton(creatorName, creator);
            // 优先其他代理，贴近用户侧
            List<BeanPostProcessor> beanPostProcessors = ((AbstractBeanFactory) factory).getBeanPostProcessors();
            int i = 0;
            for (; i < beanPostProcessors.size(); i++) {
                BeanPostProcessor beanPostProcessor = beanPostProcessors.get(i);
                if (beanPostProcessor instanceof EnhanceBeanPostProcessor) {
                    break;
                }
            }
            int insertIdx = 0;
            if (i < beanPostProcessors.size()) {
                insertIdx = i + 1; // after EnhanceBeanPostProcessor
            }
            // 低版本spring用的不是CopyOnWriteArrayList可能导致ConcurrentModificationException
            ((AbstractBeanFactory)factory).getBeanPostProcessors().add(insertIdx, creator);

            // 销毁已创建的bean及关联bean
            for (String name : beanNamesForType) {
                clearBeanCache(name);
                registry.destroySingleton(name);
                LOG.debug("Enhance class {} re-proxy bean: {}", enhanceClass.getClassName(), name);
            }

            // for (String name : beanNamesForType) {
            //     Object bean = factory.getBean(name);
            //     if (bean instanceof Advised) {
            //         Advised advised = (Advised) bean;
            //         if (!advised.isFrozen()) {
            //             advised.removeAdvisor(advisor);
            //             advised.addAdvisor(advisor);
            //         }
            //     }
            // }
        }
        return true;
    }

    private void clearBeanCache(String beanName) {

        AutowireCapableBeanFactory factory = context.getAutowireCapableBeanFactory();
        Map<String, Set<String>> dependentBeanMap = Reflect.on(factory).get("dependentBeanMap");
        Map<String, Set<String>> containedBeanMap = Reflect.on(factory).get("containedBeanMap");
        Set<String> effectBeanNames = new HashSet<>();
        synchronized (dependentBeanMap) {
            collectBeanNames(dependentBeanMap, beanName, effectBeanNames);
        }
        synchronized (containedBeanMap) {
            collectBeanNames(containedBeanMap, beanName, effectBeanNames);
        }

        for (String effectBeanName : effectBeanNames) {
            // 构造器缓存导致触发spring bug，构造器对象所属类是cglib构造的类，没有Generic信息，导致注入bean报错，eg. RedisReactiveHealthIndicatorAutoConfiguration
            Reflect.on(factory).callSilence("resetBeanDefinition", effectBeanName);
        }
    }

    private void collectBeanNames(Map<String, Set<String>> map, String name, Set<String> collected) {
        Set<String> values = map.get(name);
        if (CollectionUtils.isEmpty(values)) {
            return;
        }
        values.removeAll(collected);
        if (CollectionUtils.isEmpty(values)) {
            return;
        }
        collected.addAll(values);
        for (String val : values) {
            collectBeanNames(map, val, collected);
        }
    }

    private void unEnhance(int enhanceId) {
        Enhance enhance = enhancedCache.get(enhanceId);
        if (enhance != null) {
            unEnhance(enhance);
        }
    }

    // @Override
    private void unEnhance(Enhance enhance) {

        if (enhance == null) {
            return;
        }

        enhanceListeners.onUnEnhance(enhance);

        for (EnhanceClass enhanceClass : enhance.getEnhanceClasses()) {
            unEnhance(enhanceClass);
        }

        enhanceListeners.onUnEnhanced(enhance);
    }

    // @Override
    private void unEnhance(EnhanceClass enhanceClass) {

        if (enhanceClass == null) {
            return;
        }

        if (!Reflect.exist(enhanceClass.getClassName())) {
            LOG.debug("Failed to unEnhance not exist class: {}, ignored", enhanceClass.getClassName());
            return;
        }

        // Class<?> klass = Reflect.of(enhanceClass.getClassName()).get();

        // AutowireCapableBeanFactory factory = context.getAutowireCapableBeanFactory();
        // if (!(factory instanceof DefaultSingletonBeanRegistry)) {
        //     LOG.warn("BeanFactory not a DefaultSingletonBeanRegistry instance, type: {}",
        //             factory.getClass().getName());
        //     return;
        // }
        // if (!(factory instanceof AbstractBeanFactory)) {
        //     LOG.warn("BeanFactory not a AbstractBeanFactory instance, type: {}", factory.getClass().getName());
        //     return;
        // }
        // DefaultSingletonBeanRegistry registry = (DefaultSingletonBeanRegistry)factory;

        updateSpecialEnhanceMethods(enhanceClass, true);

        // 移除拦截器
        String advisorName = getAdvisorName(enhanceClass);

        if (!context.containsBean(advisorName)) {
            LOG.warn("Class not enhanced: {}", enhanceClass.getClassName());
        } else {
            EnhanceInterceptorAdvisor advisor = (EnhanceInterceptorAdvisor)context.getBean(advisorName);
            advisor.removeEnhanceMethods(enhanceClass.getEnhanceMethods());
            advisor.refresh();
            // String creatorName = getCreatorName(enhanceClass);
            // Object bean = factory.getBean(creatorName);
            // ((AbstractBeanFactory) factory).getBeanPostProcessors().remove(bean);
            // registry.destroySingleton(advisorName);
            // registry.destroySingleton(creatorName);

            // // 销毁已创建的bean及关联bean
            // String[] beanNamesForType = context.getBeanNamesForType(klass);
            // for (String name : beanNamesForType) {
            // registry.destroySingleton(name);
            // Loggers.PLUGIN.info("SimpleAopPlugin {} re-proxy bean: {}",
            // wrapper.getInterceptor().getClass().getName(), name);
            // }

            // String[] beanNamesForType = context.getBeanNamesForType(klass);
            // for (String name : beanNamesForType) {
            // Object bean1 = factory.getBean(name);
            // if (bean1 instanceof Advised) {
            // Advised advised = (Advised) bean1;
            // if (!advised.isFrozen()) {
            // for (Advisor advisor1 : advised.getAdvisors()) {
            // if (advisor1 instanceof EnhanceInterceptorAdvisor) {
            // EnhanceInterceptorAdvisor enhanceInterceptorAdvisor =
            // (EnhanceInterceptorAdvisor) advisor1;
            // if (enhanceInterceptorAdvisor.getName().equals(advisorName)) {
            // // advised.removeAdvisor(advisor);
            // // LOG.info("SimpleAopPlugin {} re-proxy bean: {}",
            // // wrapper.getInterceptor().getClass().getName(), name);
            // break;
            // }
            // }
            // }
            // }
            // }
            // }
        }
    }

    private String getAdvisorName(EnhanceClass enhanceClass) {
        return enhanceClass.getClassName() + ".ENHANCE.ADVISOR";
    }

    private String getCreatorName(EnhanceClass enhanceClass) {
        return enhanceClass.getClassName() + ".ENHANCE.CREATOR";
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

        if (!CollectionUtils.isEmpty(constructorEnhanceMethods) && !enhanceClazz.isInterface() /* 接口没有构造函数 */) {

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

        if (!CollectionUtils.isEmpty(staticInitializerEnhanceMethods)) {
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

    private static void sort(List<EnhanceBehavior> enhanceBehaviors) {
        AnnotationAwareOrderComparator.sort(enhanceBehaviors);
    }

    private void refresh() {

    }

    private static List<EnhanceMethod> filterSpecialEnhanceMethods(Collection<EnhanceMethod> enhanceMethods) {
        return enhanceMethods.stream()
                .filter(m -> m.getName().equals(EnhanceMethod.CONSTRUCTOR)
                        || m.getName().equals(EnhanceMethod.STATIC_INITIALIZER))
                .collect(Collectors.toList());
    }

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

    private static class BeanTypeAutoProxyCreator extends AbstractAutoProxyCreator {

        private Class<?> beanType;

        public void setBeanType(Class<?> beanType) {
            this.beanType = beanType;
        }

        @Override
        protected Object[] getAdvicesAndAdvisorsForBean(Class<?> beanClass, String beanName, TargetSource customTargetSource) throws BeansException {
            if (this.beanType != null) {
                if (beanType.isAssignableFrom(beanClass)) {
                    return PROXY_WITHOUT_ADDITIONAL_INTERCEPTORS;
                }
            }
            return DO_NOT_PROXY;
        }

        @Override
        protected Object createProxy(Class<?> beanClass, String beanName, Object[] specificInterceptors, TargetSource targetSource) {
            try {
                Object target = targetSource.getTarget();
                // 直接添加，不进行二次代理
                if (AopUtils.isAopProxy(target) && target instanceof Advised) {
                    Advised advised = (Advised) target;
                    Advisor[] advisors = buildAdvisors(beanName, specificInterceptors);
                    for (Advisor advisor : advisors) {
                        advised.addAdvisor(advisor);
                    }
                    return target;
                }
                return super.createProxy(beanClass, beanName, specificInterceptors, targetSource);
            } catch (Exception e) {
                LOG.error(e.getMessage(), e);
                return super.createProxy(beanClass, beanName, specificInterceptors, targetSource);
            }
        }
    }

    @Deprecated
    private static class EnhanceBeanNameAutoProxyCreator extends BeanNameAutoProxyCreator {
        @Override
        protected Object createProxy(Class<?> beanClass, String beanName, Object[] specificInterceptors, TargetSource targetSource) {
            try {
                Object target = targetSource.getTarget();
                // 直接添加，不进行二次代理
                if (AopUtils.isAopProxy(target) && target instanceof Advised) {
                    Advised advised = (Advised) target;
                    Advisor[] advisors = buildAdvisors(beanName, specificInterceptors);
                    for (Advisor advisor : advisors) {
                        advised.addAdvisor(advisor);
                    }
                    return target;
                }
                return super.createProxy(beanClass, beanName, specificInterceptors, targetSource);
            } catch (Exception e) {
                LOG.error(e.getMessage(), e);
                return super.createProxy(beanClass, beanName, specificInterceptors, targetSource);
            }
        }
    }

    // @Component
    public class EnhanceBeanPostProcessor implements BeanPostProcessor {

        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
            invokeStaticInitializer(bean, beanName);
            bean = invokeConstructor(bean, beanName);
            return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
        }

        private void invokeStaticInitializer(Object bean, String beanName) {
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
                                LOG.error("Failed to invoke enhance static initializer behavior, class: " + bean.getClass().getName()
                                        + ", behavior: " + enhanceBehavior.getClass().getName(), e);
                            }
                        }
                    }
                    // 只执行一次
                    staticInitializerEnhanceClasses.remove(enhanceClazz);
                }
            }
        }

        private Object invokeConstructor(Object bean, String beanName) {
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
                                LOG.error("Failed to invoke enhance constructor behavior, class: " + bean.getClass().getName()
                                        + ", behavior: " + enhanceBehavior.getClass().getName(), e);
                            }
                        }
                    }
                }
            }
            return bean;
        }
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

    private static class EnhanceInterceptorAdvisor extends DefaultPointcutAdvisor {

        private final String className;
        // 这个直接维护了实例的引用，注意此处的增删动作通过引用来处理
        private final List<EnhanceMethod> enhanceMethods = new CopyOnWriteArrayList<>();

        public EnhanceInterceptorAdvisor(String className) {
            this.className = className;
            setAdvice(createAdvice());
            setPointcut(createPointcut());
            setOrder(Ordered.LOWEST_PRECEDENCE);
        }

        public EnhanceInterceptorAdvisor addEnhanceMethod(EnhanceMethod enhanceMethod) {
            this.enhanceMethods.add(enhanceMethod);
            return this;
        }

        public EnhanceInterceptorAdvisor addEnhanceMethods(List<EnhanceMethod> enhanceMethods) {
            this.enhanceMethods.addAll(enhanceMethods);
            return this;
        }

        public EnhanceInterceptorAdvisor removeEnhanceMethod(EnhanceMethod enhanceMethod) {
            this.enhanceMethods.remove(enhanceMethod);
            return this;
        }

        public EnhanceInterceptorAdvisor removeEnhanceMethods(List<EnhanceMethod> enhanceMethods) {
            this.enhanceMethods.removeAll(enhanceMethods);
            return this;
        }

        public void refresh() {
            ((EnhanceInterceptor)getAdvice()).refresh(enhanceMethods);
        }

        public String getName() {
            return className;
        }

        private Advice createAdvice() {
            return new EnhanceInterceptor(enhanceMethods);
        }

        private Pointcut createPointcut() {
            Class<?> enhanceClazz = Reflect.on(className).get();
            return new Pointcut() {

                @Override
                public ClassFilter getClassFilter() {
                    // 会导致前缀相同，方法名相同的对象被误代理，几率低，忽略该问题
                    // io.github.hyfsy.demo.api.TestInterceptorApi$$EnhancerBySpringCGLIB$$39c72341
                    // return clazz -> clazz.getName().startsWith(enhanceClass.getClassName());
                    // return clazz -> clazz.isAssignableFrom(enhanceClazz);
                    return enhanceClazz::isAssignableFrom;
                }

                @Override
                public MethodMatcher getMethodMatcher() {
                    return MethodMatcher.TRUE;
                    // return new MethodMatcher() {
                    //
                    //     private final Object[] EMPTY_ARGS = new Object[0];
                    //
                    //     @Override
                    //     public boolean matches(Method method, Class<?> targetClass) {
                    //         // return matches(method, targetClass, EMPTY_ARGS);
                    //         return true;
                    //     }
                    //
                    //     @Override
                    //     public boolean isRuntime() {
                    //         return false;
                    //     }
                    //
                    //     @Override
                    //     public boolean matches(Method method, Class<?> targetClass, Object... args) {
                    //         return true;
                    //     }
                    // };
                }
            };
        }
    }

    private static class EnhanceInterceptor implements MethodInterceptor {

        private volatile Exec exec;

        public EnhanceInterceptor(List<EnhanceMethod> enhanceMethods) {
            refresh(enhanceMethods);
        }

        public void refresh(List<EnhanceMethod> enhanceMethods) {
            this.exec = Exec.build(enhanceMethods);
        }

        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            if (exec == null) {
                return invocation.proceed();
            }
            return exec.execute(invocation);
        }

        private static class Exec {

            private final Map<EnhanceMethod, EnhanceExecutor> explicitExecutors;
            private final Map<EnhanceMethod, EnhanceExecutor> implicitExecutors;

            private Exec(Map<EnhanceMethod, EnhanceExecutor> explicitExecutors, Map<EnhanceMethod, EnhanceExecutor> implicitExecutors) {
                this.explicitExecutors = explicitExecutors;
                this.implicitExecutors = implicitExecutors;
            }

            public static Exec build(List<EnhanceMethod> enhanceMethods) {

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
                implicitAggregateMethods.values().forEach(SpringEnhancer::sort);
                explicitAggregateMethods.values().forEach(SpringEnhancer::sort);
                Map<EnhanceMethod, EnhanceExecutor> explicitExecutors = buildEnhanceExecutors(explicitAggregateMethods);
                Map<EnhanceMethod, EnhanceExecutor> implicitExecutors = buildEnhanceExecutors(implicitAggregateMethods);
                return new Exec(explicitExecutors, implicitExecutors);
            }

            public Object execute(MethodInvocation invocation) throws Throwable {
                Method method = invocation.getMethod();
                EnhanceExecutor enhanceExecutor = findEnhanceExecutor(method);
                if (enhanceExecutor == null) {
                    return invocation.proceed();
                }
                return enhanceExecutor.execute(new EnhanceInterceptor.SpringInvocation(invocation));
            }

            private static void filterNonExecEnhanceMethods(Map<EnhanceMethod, List<EnhanceBehavior>> aggregateMethods) {
                List<EnhanceMethod> nonExecEnhanceMethods = SpringEnhancer.filterSpecialEnhanceMethods(aggregateMethods.keySet());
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

            private EnhanceExecutor findEnhanceExecutor(Method method) {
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

            private boolean matchMethod(Method method, EnhanceMethod enhanceMethod) {
                if (!method.getName().equals(enhanceMethod.getName())) {
                    return false;
                }
                if (enhanceMethod.getArgumentTypeNames() == null) {
                    return true;
                }
                if (method.getParameterCount() != enhanceMethod.getArgumentTypeNames().length) {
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

        private static class SpringInvocation implements Invocation {

            private final MethodInvocation invocation;
            private final Behavior behavior;

            public SpringInvocation(MethodInvocation invocation) {
                this.invocation = invocation;
                behavior = new MethodBehavior(invocation.getMethod());
            }

            @Override
            public Object invoke() throws Throwable {
                return invocation.proceed();
            }

            @Override
            public Object getTarget() {
                // 优先返回proxy对象
                if (invocation instanceof ProxyMethodInvocation) {
                    return ((ProxyMethodInvocation) invocation).getProxy();
                }
                // fallback
                return invocation.getThis();
            }

            @Override
            public Behavior getBehavior() {
                return behavior;
            }

            @Override
            public Object[] getArgs() {
                return invocation.getArguments();
            }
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
}
