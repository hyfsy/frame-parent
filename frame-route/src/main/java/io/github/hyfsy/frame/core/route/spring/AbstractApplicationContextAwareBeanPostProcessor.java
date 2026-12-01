
package io.github.hyfsy.frame.core.route.spring;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * 用于运行时获取list对象的情况，用于低版本无法使用 ObjectProvider#stream
 */
public abstract class AbstractApplicationContextAwareBeanPostProcessor
    implements BeanPostProcessor, ApplicationContextAware {

    protected ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }
}
