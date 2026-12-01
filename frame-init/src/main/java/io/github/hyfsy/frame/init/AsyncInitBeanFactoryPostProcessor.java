
package io.github.hyfsy.frame.init;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.annotation.AnnotationConfigUtils;

public class AsyncInitBeanFactoryPostProcessor implements BeanFactoryPostProcessor {

    public static final String NAME = AsyncInitBeanFactoryPostProcessor.class.getName();

    private final AsyncInitAnnotationBeanPostProcessor asyncInitAnnotationBeanPostProcessor;

    public AsyncInitBeanFactoryPostProcessor(
        AsyncInitAnnotationBeanPostProcessor asyncInitAnnotationBeanPostProcessor) {
        this.asyncInitAnnotationBeanPostProcessor = asyncInitAnnotationBeanPostProcessor;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {

        // 默认 @PostConstruct 不自动
        // 这一点主要是考虑到在class中反射获取@PostConstruct注解方法在极端情况下可能会比较耗时
        if (asyncInitAnnotationBeanPostProcessor.getProperties().isAutoMode()) {
            // return;
        }

        if (beanFactory.containsBeanDefinition(AnnotationConfigUtils.COMMON_ANNOTATION_PROCESSOR_BEAN_NAME)) {
            BeanDefinition bd =
                beanFactory.getBeanDefinition(AnnotationConfigUtils.COMMON_ANNOTATION_PROCESSOR_BEAN_NAME);
            String newClassName = asyncInitAnnotationBeanPostProcessor.getClass().getName();
            if (!newClassName.equals(bd.getBeanClassName())) {
                // log changed
            }
            bd.setBeanClassName(newClassName);
            bd.getConstructorArgumentValues().addIndexedArgumentValue(0,
                asyncInitAnnotationBeanPostProcessor.getProperties());
            bd.getConstructorArgumentValues().addIndexedArgumentValue(1,
                asyncInitAnnotationBeanPostProcessor.getInitTaskManager());
            beanFactory.registerSingleton(AnnotationConfigUtils.COMMON_ANNOTATION_PROCESSOR_BEAN_NAME,
                asyncInitAnnotationBeanPostProcessor);
        }
    }
}
