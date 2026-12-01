
package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceProxy;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.config.BeanPostProcessor;

import javax.sql.DataSource;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataSourceProxyPostProcessor implements BeanPostProcessor, BeanFactoryAware {

    private static final String TARGET_NAME_PREFIX = "scopedTarget.";

    private BeanFactory beanFactory;

    private DataSourceProxyManager dataSourceProxyManager;

    private final Map<String, Boolean> processed = new ConcurrentHashMap<>();

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DataSource) {
            bean = proxy((DataSource) bean, beanName);
        }
        return bean;
    }

    private DataSource proxy(DataSource bean, String beanName) {
        if (isProxied(bean, beanName)) {
            return bean;
        }

        return detectDataSourceProxyManager().proxy(bean);
    }

    private boolean isProxied(DataSource dataSource, String beanName) {

        // RefreshScope对象
        if (ScopedProxyUtils.isScopedTarget(beanName)) {
            beanName = beanName.substring(TARGET_NAME_PREFIX.length());
        }
        boolean initialized = processed.put(beanName, true) != null;
        if (initialized) {
            return true;
        }

        try {
            if (dataSource.isWrapperFor(ShadowDataSourceProxy.class)) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }

    private DataSourceProxyManager detectDataSourceProxyManager() {
        if (dataSourceProxyManager == null) {
            dataSourceProxyManager = beanFactory.getBean(DataSourceProxyManager.class);
        }
        return dataSourceProxyManager;
    }
}
