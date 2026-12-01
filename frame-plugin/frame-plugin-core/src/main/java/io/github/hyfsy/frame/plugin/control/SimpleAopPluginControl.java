
package io.github.hyfsy.frame.plugin.control;

import java.lang.reflect.Method;
import java.util.List;

import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.aop.Advisor;
import org.springframework.aop.ClassFilter;
import org.springframework.aop.MethodMatcher;
import org.springframework.aop.Pointcut;
import org.springframework.aop.framework.Advised;
import org.springframework.aop.framework.autoproxy.BeanNameAutoProxyCreator;
import org.springframework.aop.support.DefaultPointcutAdvisor;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanFactory;
import org.springframework.beans.factory.support.DefaultSingletonBeanRegistry;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.Ordered;
import org.springframework.util.ClassUtils;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.api.spring.SimpleAopPlugin;

/**
 * 基于字节码的需要提早插件的安装时间，且不一定兼容spring生态，需改动的地方较大，临时先用这个简易功能实现
 * <p>
 * 使用基于字节码的情况，另外还需要考虑到skywalking等链路追踪工具的字节码侵入导致的不兼容功能
 */
public class SimpleAopPluginControl implements PluginControl<SimpleAopPlugin>, ApplicationContextAware {

    private ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    @Override
    public void enable(SimpleAopPlugin simpleAopPlugin) {

        List<SimpleAopPlugin.Interceptor> interceptors = simpleAopPlugin.interceptors();
        if (interceptors == null) {
            return;
        }
        for (SimpleAopPlugin.Interceptor interceptor : interceptors) {
            InterceptorPluginWrapper wrapper = new InterceptorPluginWrapper(interceptor);

            Class<?> klass = checkConditionAndReturnInterceptedClass(wrapper);
            if (klass == null) {
                return;
            }

            AutowireCapableBeanFactory factory = context.getAutowireCapableBeanFactory();
            if (!(factory instanceof DefaultSingletonBeanRegistry)) {
                Loggers.PLUGIN.warn("BeanFactory not a DefaultSingletonBeanRegistry instance, type: {}",
                    factory.getClass().getName());
                return;
            }
            if (!(factory instanceof AbstractBeanFactory)) {
                Loggers.PLUGIN.warn("BeanFactory not a ConfigurableBeanFactory instance, type: {}",
                    factory.getClass().getName());
                return;
            }
            DefaultSingletonBeanRegistry registry = (DefaultSingletonBeanRegistry)factory;

            // 注册拦截器
            String advisorName = getAdvisorName(wrapper);
            if (context.containsBean(advisorName)) {
                Loggers.PLUGIN.warn("SimpleAopPlugin {} already enabled",
                    wrapper.getInterceptor().getClass().getName());
            } else {
                PluginInterceptorAdvisor advisor = new PluginInterceptorAdvisor(wrapper);
                BeanNameAutoProxyCreator creator = new BeanNameAutoProxyCreator();
                ClassLoader bcl = ((AbstractBeanFactory)factory).getBeanClassLoader();
                if (bcl != null) {
                    creator.setBeanClassLoader(bcl);
                }
                creator.setBeanFactory(factory);
                String[] beanNamesForType = context.getBeanNamesForType(klass);
                creator.setBeanNames(beanNamesForType);
                creator.setInterceptorNames(advisorName);
                creator.setOrder(Ordered.LOWEST_PRECEDENCE);
                creator.setProxyTargetClass(true);

                // 下面添加处理器前，先对已有的进行处理，有bug先忽略
                for (String name : beanNamesForType) {
                    Object bean = factory.getBean(name);
                    if (bean instanceof Advised) {
                        Advised advised = (Advised)bean;
                        if (!advised.isFrozen()) {
                            boolean needAdd = true;
                            for (Advisor advisor1 : advised.getAdvisors()) {
                                if (advisor1 instanceof PluginInterceptorAdvisor) {
                                    PluginInterceptorAdvisor pluginInterceptorAdvisor =
                                        (PluginInterceptorAdvisor)advisor1;
                                    if (pluginInterceptorAdvisor.getName().equals(wrapper.toString())) {
                                        // advised.removeAdvisor(advisor1);
                                        needAdd = false;
                                        break;
                                    }
                                }
                            }
                            if (needAdd) {
                                advised.addAdvisor(advisor);
                                Loggers.PLUGIN.info("SimpleAopPlugin {} re-proxy bean: {}",
                                    wrapper.getInterceptor().getClass().getName(), name);
                            }
                        }
                    }
                }

                registry.registerSingleton(advisorName, advisor);
                String creatorName = getCreatorName(wrapper);
                registry.registerSingleton(creatorName, creator);
                // 第一个优先其他代理，贴近用户侧
                ((AbstractBeanFactory)factory).getBeanPostProcessors().add(0, creator);

                // // 销毁已创建的bean及关联bean
                // for (String name : beanNamesForType) {
                // registry.destroySingleton(name);
                // Loggers.PLUGIN.info("SimpleAopPlugin {} re-proxy bean: {}",
                // wrapper.getInterceptor().getClass().getName(), name);
                // }
                //
                // for (String s : beanNamesForType) {
                // Object bean = factory.getBean(s);
                // if (bean instanceof Advised) {
                // Advised advised = (Advised) bean;
                // if (!advised.isFrozen()) {
                // advised.addAdvisor(advisor);
                // }
                // }
                // }
            }
        }

    }

    @Override
    public void disable(SimpleAopPlugin simpleAopPlugin) {
        List<SimpleAopPlugin.Interceptor> interceptors = simpleAopPlugin.interceptors();
        if (interceptors == null) {
            return;
        }
        for (SimpleAopPlugin.Interceptor interceptor : interceptors) {
            InterceptorPluginWrapper wrapper = new InterceptorPluginWrapper(interceptor);

            Class<?> klass = checkConditionAndReturnInterceptedClass(wrapper);
            if (klass == null) {
                return;
            }

            AutowireCapableBeanFactory factory = context.getAutowireCapableBeanFactory();
            if (!(factory instanceof DefaultSingletonBeanRegistry)) {
                Loggers.PLUGIN.warn("BeanFactory not a DefaultSingletonBeanRegistry instance, type: {}",
                    factory.getClass().getName());
                return;
            }
            if (!(factory instanceof AbstractBeanFactory)) {
                Loggers.PLUGIN.warn("BeanFactory not a AbstractBeanFactory instance, type: {}",
                    factory.getClass().getName());
                return;
            }
            DefaultSingletonBeanRegistry registry = (DefaultSingletonBeanRegistry)factory;

            // 移除拦截器
            String advisorName = getAdvisorName(wrapper);

            if (!context.containsBean(advisorName)) {
                Loggers.PLUGIN.warn("SimpleAopPlugin {} already disabled",
                    wrapper.getInterceptor().getClass().getName());
            } else {
                String creatorName = getCreatorName(wrapper);
                Object bean = factory.getBean(creatorName);
                ((AbstractBeanFactory)factory).getBeanPostProcessors().remove(bean);
                registry.destroySingleton(advisorName);
                registry.destroySingleton(creatorName);

                // // 销毁已创建的bean及关联bean
                // String[] beanNamesForType = context.getBeanNamesForType(klass);
                // for (String name : beanNamesForType) {
                // registry.destroySingleton(name);
                // Loggers.PLUGIN.info("SimpleAopPlugin {} re-proxy bean: {}",
                // wrapper.getInterceptor().getClass().getName(), name);
                // }

                String[] beanNamesForType = context.getBeanNamesForType(klass);
                for (String name : beanNamesForType) {
                    Object bean1 = factory.getBean(name);
                    if (bean1 instanceof Advised) {
                        Advised advised = (Advised)bean1;
                        if (!advised.isFrozen()) {
                            for (Advisor advisor : advised.getAdvisors()) {
                                if (advisor instanceof PluginInterceptorAdvisor) {
                                    PluginInterceptorAdvisor pluginInterceptorAdvisor =
                                        (PluginInterceptorAdvisor)advisor;
                                    if (pluginInterceptorAdvisor.getName().equals(wrapper.toString())) {
                                        advised.removeAdvisor(advisor);
                                        Loggers.PLUGIN.info("SimpleAopPlugin {} re-proxy bean: {}",
                                            wrapper.getInterceptor().getClass().getName(), name);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private Class<?> checkConditionAndReturnInterceptedClass(InterceptorPluginWrapper wrapper) {
        SimpleAopPlugin.Condition condition = wrapper.getCondition();
        if (condition == null) {
            Loggers.PLUGIN.warn("@SimpleAopPlugin.Condition not found on class {}",
                wrapper.getInterceptor().getClass().getName());
            return null;
        }

        String clazz = condition.Class();
        String method = condition.Method();

        boolean methodMatched = false;
        Class<?> klass = null;
        try {
            klass = ClassUtils.forName(clazz, null);
            Method[] declaredMethods = klass.getDeclaredMethods();
            for (Method declaredMethod : declaredMethods) {
                if (declaredMethod.getName().equals(method)) {
                    methodMatched = true;
                }
            }
        } catch (ClassNotFoundException e) {
            Loggers.PLUGIN.warn("Interceptor class {} not found, interceptor: {}", clazz,
                wrapper.getInterceptor().getClass().getName());
            return null;
        }

        // 无匹配方法，不处理
        if (!methodMatched) {
            Loggers.PLUGIN.warn("Interceptor method {}#{} not found, interceptor: {}", clazz, method,
                wrapper.getInterceptor().getClass().getName());
            return null;
        }
        return klass;
    }

    private String getAdvisorName(InterceptorPluginWrapper wrapper) {
        return wrapper.toString() + "_ADVISOR";
    }

    private String getCreatorName(InterceptorPluginWrapper wrapper) {
        return wrapper.toString() + "_CREATOR";
    }

    private static class InterceptorPluginWrapper {

        private final SimpleAopPlugin.Interceptor interceptor;

        private SimpleAopPlugin.Condition condition;

        public InterceptorPluginWrapper(SimpleAopPlugin.Interceptor interceptor) {
            this.interceptor = interceptor;
            SimpleAopPlugin.Condition annotation =
                interceptor.getClass().getAnnotation(SimpleAopPlugin.Condition.class);
            if (annotation != null) {
                condition = annotation;
            }
        }

        public SimpleAopPlugin.Interceptor getInterceptor() {
            return interceptor;
        }

        public SimpleAopPlugin.Condition getCondition() {
            return condition;
        }

        @Override
        public String toString() {
            return "InterceptorPluginWrapper[" + "i=" + interceptor.getClass().getName() + "|c=" + condition.Class()
                + "|m=" + condition.Method() + ']';
        }
    }

    private static class PluginInterceptorAdvisor extends DefaultPointcutAdvisor {
        private final InterceptorPluginWrapper wrapper;

        public PluginInterceptorAdvisor(InterceptorPluginWrapper wrapper) {
            this.wrapper = wrapper;
            setAdvice(createAdvice());
            setPointcut(createPointcut());
            setOrder(Ordered.LOWEST_PRECEDENCE);
        }

        public String getName() {
            return wrapper.toString();
        }

        private Advice createAdvice() {
            return new PluginInterceptor(wrapper.getInterceptor());
        }

        private Pointcut createPointcut() {
            SimpleAopPlugin.Condition condition = wrapper.getCondition();
            return new Pointcut() {

                @Override
                public ClassFilter getClassFilter() {
                    // 会导致前缀相同，方法名相同的对象被误代理，几率低，忽略该问题
                    // io.github.hyfsy.demo.api.TestInterceptorApi$$EnhancerBySpringCGLIB$$39c72341
                    return clazz -> clazz.getName().startsWith(condition.Class());
                }

                @Override
                public MethodMatcher getMethodMatcher() {
                    return new MethodMatcher() {
                        @Override
                        public boolean matches(Method method, Class<?> targetClass) {
                            return method.getName().equals(condition.Method());
                        }

                        @Override
                        public boolean isRuntime() {
                            return false;
                        }

                        @Override
                        public boolean matches(Method method, Class<?> targetClass, Object... args) {
                            return matches(method, targetClass);
                        }
                    };
                }
            };
        }
    }

    private static class PluginInterceptor implements MethodInterceptor {

        private final SimpleAopPlugin.Interceptor interceptor;

        public PluginInterceptor(SimpleAopPlugin.Interceptor interceptor) {
            this.interceptor = interceptor;
        }

        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {

            Object beforeResult = interceptor.beforeInvoke(invocation.getThis(), invocation.getArguments());
            if (beforeResult != null) {
                return beforeResult;
            }

            try {
                Object result = invocation.proceed();
                Object afterResult = interceptor.afterReturning(result);
                if (afterResult != null) {
                    result = afterResult;
                }
                return result;
            } catch (Throwable t) {
                interceptor.afterThrowing(t);
                throw t;
            }
        }
    }
}
