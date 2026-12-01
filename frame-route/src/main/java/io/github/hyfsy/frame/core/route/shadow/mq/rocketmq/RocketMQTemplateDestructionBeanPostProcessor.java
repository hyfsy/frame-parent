package io.github.hyfsy.frame.core.route.shadow.mq.rocketmq;

import org.apache.rocketmq.client.consumer.DefaultLitePullConsumer;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.DestructionAwareBeanPostProcessor;
import org.springframework.beans.factory.support.DefaultSingletonBeanRegistry;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import java.util.Map;

public class RocketMQTemplateDestructionBeanPostProcessor implements DestructionAwareBeanPostProcessor, ApplicationContextAware {

    private ApplicationContext context;

    @Override
    public boolean requiresDestruction(Object bean) {
        return bean instanceof RocketMQTemplate;
    }

    @Override
    public void setApplicationContext(ApplicationContext context) throws BeansException {
        this.context = context;
    }

    @Override
    public void postProcessBeforeDestruction(Object bean, String beanName) throws BeansException {
        RocketMQTemplate rocketMQTemplate = (RocketMQTemplate) bean;

        DefaultMQProducer producer = rocketMQTemplate.getProducer();
        DefaultLitePullConsumer consumer = rocketMQTemplate.getConsumer();

        if (producer != null) {
            Map<String, DefaultMQProducer> producers = context.getBeansOfType(DefaultMQProducer.class);
            for (Map.Entry<String, DefaultMQProducer> entry : producers.entrySet()) {
                if (entry.getValue() == producer) {
                    DefaultSingletonBeanRegistry registry = (DefaultSingletonBeanRegistry) context.getAutowireCapableBeanFactory();
                    registry.destroySingleton(entry.getKey());
                }
            }
        }

        if (consumer != null) {
            Map<String, DefaultLitePullConsumer> consumers = context.getBeansOfType(DefaultLitePullConsumer.class);
            for (Map.Entry<String, DefaultLitePullConsumer> entry : consumers.entrySet()) {
                if (entry.getValue() == consumer) {
                    DefaultSingletonBeanRegistry registry = (DefaultSingletonBeanRegistry) context.getAutowireCapableBeanFactory();
                    registry.destroySingleton(entry.getKey());
                }
            }
        }

    }
}
