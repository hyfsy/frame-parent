
package io.github.hyfsy.frame.core.route.message.rocketmq;

import io.github.hyfsy.frame.message.config.MQConfiguration;
import org.apache.rocketmq.client.consumer.DefaultLitePullConsumer;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.spring.support.DefaultRocketMQListenerContainer;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;

/**
 * BeanPostProcessor
 * 方法存在有些bean过早初始化的情况，有些场景下会有问题，如{@link MQConfiguration#messageTransactionAdvisor}
 * <p>
 * 用 ContextRefreshedEvent 保证所有listenerContainer都初始化完毕，安全，但在对象start后执行，业务上会有问题
 */
public class RocketMQDomainModelPostProcessor implements ApplicationListener<ContextRefreshedEvent>, BeanPostProcessor {

    // 消费者的订阅行为能否支持动态变更

    @Autowired
    private ObjectProvider<RocketMQDomainModelOperator> rocketMQDomainModelOperators;

    // 在这些对象的start方法调用前处理
    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DefaultMQProducer) {
            DefaultMQProducer defaultMQProducer = (DefaultMQProducer)bean;
            operate(defaultMQProducer);
        } else if (bean instanceof DefaultMQPushConsumer) {
            DefaultMQPushConsumer defaultMQPushConsumer = (DefaultMQPushConsumer)bean;
            operate(defaultMQPushConsumer);
        } else if (bean instanceof DefaultLitePullConsumer) {
            DefaultLitePullConsumer defaultLitePullConsumer = (DefaultLitePullConsumer)bean;
            operate(defaultLitePullConsumer);
        } else if (bean instanceof DefaultRocketMQListenerContainer) {
            DefaultRocketMQListenerContainer defaultRocketMQListenerContainer = (DefaultRocketMQListenerContainer)bean;
            DefaultMQPushConsumer consumer = defaultRocketMQListenerContainer.getConsumer();
            operate(consumer);
        }
        return bean;
    }

    protected void operate(DefaultMQProducer defaultMQProducer) {
        rocketMQDomainModelOperators.forEach(o -> o.operate(defaultMQProducer));
    }

    protected void operate(DefaultMQPushConsumer defaultMQPushConsumer) {
        rocketMQDomainModelOperators.forEach(o -> o.operate(defaultMQPushConsumer));
    }

    protected void operate(DefaultLitePullConsumer defaultLitePullConsumer) {
        rocketMQDomainModelOperators.forEach(o -> o.operate(defaultLitePullConsumer));
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        // ApplicationContext context = event.getApplicationContext();
        // operateProducer(context);
        // operatePushConsumer(context);
        // operatePullConsumer(context);
        // operateListenerContainer(context);
    }

    private void operateProducer(ApplicationContext context) {
        String[] beanNamesForType = context.getBeanNamesForType(DefaultMQProducer.class);
        for (String name : beanNamesForType) {
            DefaultMQProducer defaultMQProducer = context.getBean(name, DefaultMQProducer.class);
            operate(defaultMQProducer);
        }
    }

    private void operatePushConsumer(ApplicationContext context) {
        String[] beanNamesForType = context.getBeanNamesForType(DefaultMQPushConsumer.class);
        for (String name : beanNamesForType) {
            DefaultMQPushConsumer defaultMQPushConsumer = context.getBean(name, DefaultMQPushConsumer.class);
            operate(defaultMQPushConsumer);
        }
    }

    private void operatePullConsumer(ApplicationContext context) {
        String[] beanNamesForType = context.getBeanNamesForType(DefaultLitePullConsumer.class);
        for (String name : beanNamesForType) {
            DefaultLitePullConsumer defaultLitePullConsumer = context.getBean(name, DefaultLitePullConsumer.class);
            operate(defaultLitePullConsumer);
        }
    }

    private void operateListenerContainer(ApplicationContext context) {
        String[] beanNamesForType = context.getBeanNamesForType(DefaultRocketMQListenerContainer.class);
        for (String name : beanNamesForType) {
            DefaultRocketMQListenerContainer defaultRocketMQListenerContainer =
                context.getBean(name, DefaultRocketMQListenerContainer.class);
            DefaultMQPushConsumer consumer = defaultRocketMQListenerContainer.getConsumer();
            operate(consumer);
        }
    }
}
