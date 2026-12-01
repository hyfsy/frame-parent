
package io.github.hyfsy.frame.message.rabbitmq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * 两个callback改为spring注入形式，注意此为全局性
 */
public class RabbitTemplateCallbackCustomizer implements BeanPostProcessor, BeanFactoryAware {

    private BeanFactory beanFactory;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof RabbitTemplate) {
            try {
                ((RabbitTemplate)bean).setReturnCallback(beanFactory.getBean(RabbitTemplate.ReturnCallback.class));
            } catch (NoSuchBeanDefinitionException ignored) {
            } catch (IllegalStateException e) {
                if (!"Only one ReturnCallback is supported by each RabbitTemplate".equals(e.getMessage())) {
                    throw e;
                }
            }
            try {
                ((RabbitTemplate)bean).setConfirmCallback(beanFactory.getBean(RabbitTemplate.ConfirmCallback.class));
            } catch (NoSuchBeanDefinitionException ignored) {
            } catch (IllegalStateException e) {
                if (!"Only one ConfirmCallback is supported by each RabbitTemplate".equals(e.getMessage())) {
                    throw e;
                }
            }
        }

        return bean;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        this.beanFactory = beanFactory;
    }
}
