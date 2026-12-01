
package io.github.hyfsy.frame.core.route.message.rocketmq.simplified;

import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.hook.ConsumeMessageHook;
import org.apache.rocketmq.client.hook.FilterMessageHook;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;

import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;

public class SimplifiedRocketMQInjector implements BeanPostProcessor {

    // consumer
    @Autowired
    protected ObjectProvider<FilterMessageHook> filterMessageHookList;
    @Autowired
    protected ObjectProvider<ConsumeMessageHook> consumeMessageHookList;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {

        if (bean instanceof DefaultRocketMQListenerContainer) {
            DefaultRocketMQListenerContainer container = (DefaultRocketMQListenerContainer)bean;
            injectPushConsumer(container.getConsumer());
        }

        return bean;
    }

    protected void injectPushConsumer(DefaultMQPushConsumer defaultMQPushConsumer) {
        for (FilterMessageHook filterMessageHook : filterMessageHookList) {
            defaultMQPushConsumer.getDefaultMQPushConsumerImpl().registerFilterMessageHook(filterMessageHook);
        }
        for (ConsumeMessageHook consumeMessageHook : consumeMessageHookList) {
            defaultMQPushConsumer.getDefaultMQPushConsumerImpl().registerConsumeMessageHook(consumeMessageHook);
        }
    }
}
