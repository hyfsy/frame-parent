

package io.github.hyfsy.frame.core.domain;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * 
 *
 * @since 1.0.0
 * @author hyf
 */
@Component("domainApplicationContextHelper")
public class DomainApplicationContextHelper implements ApplicationContextAware {

    private static ApplicationContext applicationContext;

    public static <T> T getBean(Class<T> requiredType) {
        T beanInstance = null;
        // 优先按type查
        try {
            beanInstance = (T)getApplicationContext().getBean(requiredType);
        } catch (Exception e) {
        }
        // 按name查
        if (beanInstance == null) {
            String simpleName = requiredType.getSimpleName();
            // 首字母小写
            simpleName = Character.toLowerCase(simpleName.charAt(0)) + simpleName.substring(1);
            try {
                beanInstance = (T)getApplicationContext().getBean(simpleName);
            } catch (BeansException e) {
            }
        }
        if (beanInstance == null) {
            throw new RuntimeException("Component " + requiredType + " can not be found in Spring Container");
        }
        return beanInstance;
    }

    public static Object getBean(String name) {
        return getApplicationContext().getBean(name);
    }

    public static <T> T getBean(String name, Class<T> requiredType) {
        return getApplicationContext().getBean(name, requiredType);
    }

    public static <T> T getBean(Class<T> requiredType, Object... params) {
        return getApplicationContext().getBean(requiredType, params);
    }

    public static ApplicationContext getApplicationContext() {
        assertApplicationContextInitialized();
        return DomainApplicationContextHelper.applicationContext;
    }

    private static void assertApplicationContextInitialized() {
        if (applicationContext == null) {
            throw new IllegalStateException("ApplicationContext has not been refreshed");
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        DomainApplicationContextHelper.applicationContext = applicationContext;
    }
}
