
package io.github.hyfsy.frame.core.route.message.rocketmq.simplified;

import java.lang.reflect.Method;
import java.util.List;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.*;
import org.apache.rocketmq.common.message.MessageExt;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;

/**
 * 每个消息消费时添加路由信息
 */
public class SimplifiedRocketMQPushConsumerRouteWrapper implements BeanPostProcessor {

    private final static Logger log = LoggerFactory.getLogger(DefaultRocketMQListenerContainer.class);

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DefaultRocketMQListenerContainer) {
            DefaultRocketMQListenerContainer container = (DefaultRocketMQListenerContainer)bean;

            ConsumeMode consumeMode = container.getConsumeMode();
            DefaultMQPushConsumer consumer = container.getConsumer();
            switch (consumeMode) {
                case ORDERLY:
                    consumer.setMessageListener(new DefaultMessageListenerOrderly(container));
                    break;
                case CONCURRENTLY:
                    consumer.setMessageListener(new DefaultMessageListenerConcurrently(container));
                    break;
                default:
                    throw new IllegalArgumentException("Property 'consumeMode' was wrong.");
            }
        }

        return bean;
    }

    private void handleMessage(DefaultRocketMQListenerContainer container, MessageExt messageExt) {
        RouteDataBinder.bind(messageExt::getUserProperty);
        try {
            handleMessage0(container, messageExt);
        } finally {
            RouteDataBinder.unbind();
        }
    }

    private void handleMessage0(DefaultRocketMQListenerContainer container, MessageExt messageExt) {
        Method handleMessageMethod =
            ReflectionUtils.findMethod(DefaultRocketMQListenerContainer.class, "handleMessage", MessageExt.class);
        ReflectionUtils.makeAccessible(handleMessageMethod);
        ReflectionUtils.invokeMethod(handleMessageMethod, container, messageExt);
    }

    public class DefaultMessageListenerConcurrently implements MessageListenerConcurrently {

        private final DefaultRocketMQListenerContainer container;

        public DefaultMessageListenerConcurrently(DefaultRocketMQListenerContainer container) {
            this.container = container;
        }

        @Override
        public ConsumeConcurrentlyStatus consumeMessage(List<MessageExt> msgs, ConsumeConcurrentlyContext context) {
            for (MessageExt messageExt : msgs) {
                log.debug("received msg: {}", messageExt);
                try {
                    long now = System.currentTimeMillis();
                    handleMessage(container, messageExt);
                    long costTime = System.currentTimeMillis() - now;
                    log.debug("consume {} cost: {} ms", messageExt.getMsgId(), costTime);
                } catch (Exception e) {
                    log.warn("consume message failed. messageId:{}, topic:{}, reconsumeTimes:{}", messageExt.getMsgId(),
                        messageExt.getTopic(), messageExt.getReconsumeTimes(), e);
                    context.setDelayLevelWhenNextConsume(container.getDelayLevelWhenNextConsume());
                    return ConsumeConcurrentlyStatus.RECONSUME_LATER;
                }
            }

            return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
        }
    }

    public class DefaultMessageListenerOrderly implements MessageListenerOrderly {

        private final DefaultRocketMQListenerContainer container;

        public DefaultMessageListenerOrderly(DefaultRocketMQListenerContainer container) {
            this.container = container;
        }

        @Override
        public ConsumeOrderlyStatus consumeMessage(List<MessageExt> msgs, ConsumeOrderlyContext context) {
            for (MessageExt messageExt : msgs) {
                log.debug("received msg: {}", messageExt);
                try {
                    long now = System.currentTimeMillis();
                    handleMessage(container, messageExt);
                    long costTime = System.currentTimeMillis() - now;
                    log.debug("consume {} cost: {} ms", messageExt.getMsgId(), costTime);
                } catch (Exception e) {
                    log.warn("consume message failed. messageId:{}, topic:{}, reconsumeTimes:{}", messageExt.getMsgId(),
                        messageExt.getTopic(), messageExt.getReconsumeTimes(), e);
                    context.setSuspendCurrentQueueTimeMillis(container.getDelayLevelWhenNextConsume());
                    return ConsumeOrderlyStatus.SUSPEND_CURRENT_QUEUE_A_MOMENT;
                }
            }

            return ConsumeOrderlyStatus.SUCCESS;
        }
    }
}
