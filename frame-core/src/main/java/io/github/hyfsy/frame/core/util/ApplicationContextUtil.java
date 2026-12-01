

package io.github.hyfsy.frame.core.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
public class ApplicationContextUtil implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    public static <T> T getBean(Class<T> requiredType) {
        return getApplicationContext().getBean(requiredType);
    }

    public static Object getBean(String name) {
        return getApplicationContext().getBean(name);
    }

    public static <T> T getBean(String name, Class<T> requiredType) {
        return getApplicationContext().getBean(name, requiredType);
    }

    public static void autowire(Object o) {
        getApplicationContext().getAutowireCapableBeanFactory().autowireBean(o);
    }

    public static void initialize(Object o) {
        initialize(o, null /* BeanNameAware/BeanPostProcessor#(?, beanName) invalid */);
    }

    public static void initialize(Object o, String beanName) {
        getApplicationContext().getAutowireCapableBeanFactory().initializeBean(o, beanName);
    }

    public static ApplicationContext getApplicationContext() {
        assertApplicationContextInitialized();
        return applicationContext;
    }

    private static void assertApplicationContextInitialized() {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext has not been refreshed");
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        ApplicationContextUtil.applicationContext = applicationContext;
    }
}