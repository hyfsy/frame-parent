package io.github.hyfsy.frame.core.route.shadow.baffle.feign;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

public class FeignBaffleBeanPostProcessor implements BeanPostProcessor, BeanFactoryAware {

    private BeanDefinitionRegistry registry;
    private BeanFactory beanFactory;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (registry != null) {
            boolean proxyClass = Proxy.isProxyClass(bean.getClass());
            if (proxyClass) {
                BeanDefinition beanDefinition = registry.getBeanDefinition(beanName);
                Object decode404 = beanDefinition.getPropertyValues().get("decode404");
                if (decode404 != null) {
                    bean = proxy(bean);
                } else {
                    Object feignClientsRegistrarFactoryBean =
                            beanDefinition.getAttribute("feignClientsRegistrarFactoryBean");
                    if (feignClientsRegistrarFactoryBean != null) {
                        bean = proxy(bean);
                    }
                }
            }
        }

        return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
        if (beanFactory instanceof BeanDefinitionRegistry) {
            this.registry = (BeanDefinitionRegistry)beanFactory;
        }
    }

    private Object proxy(Object target) {
        BaffleInvocationHandler baffleInvocationHandler = new BaffleInvocationHandler(target, beanFactory);
        Set<Class<?>> allInterfaceClasses = getAllInterfaces(target.getClass());
        ClassLoader classLoader = target.getClass().getClassLoader();
        return Proxy.newProxyInstance(classLoader, allInterfaceClasses.toArray(new Class[0]), baffleInvocationHandler);
    }

    private static Set<Class<?>> getAllInterfaces(Class<?> targetClass) {
        // 只拿第一层级的
        Set<Class<?>> interfaces = new LinkedHashSet<>();
        Class<?> tempClass = targetClass;
        while (tempClass != null && tempClass != Object.class) {
            interfaces.addAll(Arrays.asList(tempClass.getInterfaces()));
            tempClass = tempClass.getSuperclass();
        }
        return interfaces;
    }

}
