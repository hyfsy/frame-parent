
package io.github.hyfsy.frame.core.route.governance.message.rocketmq.simplified;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.MessageSelector;
import org.apache.rocketmq.spring.annotation.SelectorType;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationListener;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.governance.message.rocketmq.DynamicSelectorExpressionManipulator;
import io.github.hyfsy.frame.core.route.governance.message.MessageGrayConfigChangedEvent;
import io.github.hyfsy.frame.core.route.governance.message.rocketmq.SelectorExpressionManipulator;
import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;

public class SimplifiedRocketMQConsumerReSubscriber
    implements BeanPostProcessor, ApplicationListener<MessageGrayConfigChangedEvent> {

    private final Map<DefaultRocketMQListenerContainer, String> CACHE = new ConcurrentHashMap<>();

    private final ObjectProvider<DynamicSelectorExpressionManipulator> dynamicSelectorExpressionManipulator;

    public SimplifiedRocketMQConsumerReSubscriber(
        ObjectProvider<DynamicSelectorExpressionManipulator> dynamicSelectorExpressionManipulator) {
        this.dynamicSelectorExpressionManipulator = dynamicSelectorExpressionManipulator;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DefaultRocketMQListenerContainer) {
            DefaultRocketMQListenerContainer container = (DefaultRocketMQListenerContainer)bean;
            CACHE.put(container, createCacheKey(container.getSelectorType(), container.getSelectorExpression()));
            reSubscribe(container);
        }

        return bean;
    }

    @Override
    public void onApplicationEvent(MessageGrayConfigChangedEvent event) {
        reSubscribeAll();
    }

    public void reSubscribeAll() {
        for (DefaultRocketMQListenerContainer container : CACHE.keySet()) {
            reSubscribe(container);
        }
    }

    public void reSubscribe(DefaultRocketMQListenerContainer container) {

        DynamicSelectorExpressionManipulator manipulator = dynamicSelectorExpressionManipulator.getIfAvailable();
        if (manipulator == null) {
            return;
        }
        SelectorExpressionManipulator.Pair pair =
            manipulator.manipulate(container.getSelectorType(), container.getSelectorExpression());

        SelectorType selectorType = pair.getSelectorType();
        String selectorExpression = pair.getSelectorExpression();

        String oldSelectorExpressionCacheKey = CACHE.get(container);
        String newSelectorExpressionCacheKey = createCacheKey(selectorType, selectorExpression);
        // not change
        if (StringUtils.hasText(oldSelectorExpressionCacheKey)
            && oldSelectorExpressionCacheKey.equals(newSelectorExpressionCacheKey)) {
            return;
        }

        DefaultMQPushConsumer consumer = container.getConsumer();
        String topic = container.getTopic();

        try {
            switch (selectorType) {
                case TAG:
                    consumer.subscribe(topic, selectorExpression);
                    break;
                case SQL92:
                    consumer.subscribe(topic, MessageSelector.bySql(selectorExpression));
                    break;
                default:
                    throw new IllegalArgumentException("Property 'selectorType' was wrong.");
            }
            CACHE.put(container, newSelectorExpressionCacheKey);
        } catch (Exception e) {
            throw new IllegalStateException("resubscribe failed", e);
        }
    }

    private String createCacheKey(SelectorType selectorType, String selectorExpression) {
        return selectorType.name() + ":" + selectorExpression;
    }
}
