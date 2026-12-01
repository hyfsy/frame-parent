package io.github.hyfsy.frame.core.route.shadow.mq.rocketmq.copy;

import java.lang.annotation.Annotation;
import java.util.Map;

import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import org.apache.rocketmq.spring.annotation.ConsumeMode;
import org.apache.rocketmq.spring.annotation.MessageModel;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.annotation.SelectorType;
import io.github.hyfsy.frame.message.rocketmq.copy.DefaultRocketMQListenerContainer;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.support.GenericApplicationContext;
import org.springframework.core.Ordered;

// frame-message owner
public class ShadowMessageRocketMQListenerRegister implements SmartInitializingSingleton, ApplicationContextAware, Ordered {

    private ConfigurableApplicationContext applicationContext;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = (ConfigurableApplicationContext) applicationContext;
    }

    @Override
    public void afterSingletonsInstantiated() {
        GenericApplicationContext context = (GenericApplicationContext) applicationContext;
        Map<String, DefaultRocketMQListenerContainer> containerMap = applicationContext.getBeansOfType(DefaultRocketMQListenerContainer.class);
        for (Map.Entry<String, DefaultRocketMQListenerContainer> entry : containerMap.entrySet()) {
            String name = entry.getKey();
            String beanName = ShadowConstants.addShadowPrefix(name);
            context.registerBean(beanName, DefaultRocketMQListenerContainer.class, () -> copyContainer(entry.getValue(), beanName));
            DefaultRocketMQListenerContainer shadowContainer = context.getBean(beanName,
                    DefaultRocketMQListenerContainer.class);
            if (!shadowContainer.isRunning()) {
                try {
                    shadowContainer.start();
                } catch (Exception e) {
                    throw new RuntimeException("Started container failed: " + shadowContainer, e);
                }
            }
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }

    private DefaultRocketMQListenerContainer copyContainer(DefaultRocketMQListenerContainer container, String shadowBeanName) {
        DefaultRocketMQListenerContainer shadowContainer = new DefaultRocketMQListenerContainer();
        shadowContainer.setName(shadowBeanName);
        // 先设置，初始化属性
        shadowContainer.setRocketMQMessageListener(copyListener(container.getRocketMQMessageListener()));
        shadowContainer.setNameServer(container.getNameServer());
        shadowContainer.setAccessChannel(container.getAccessChannel());
        shadowContainer.setConsumerGroup(ShadowConstants.addShadowPrefix(container.getConsumerGroup()));
        shadowContainer.setTopic(ShadowConstants.addShadowPrefix(container.getTopic()));
        shadowContainer.setCharset(container.getCharset());
        shadowContainer.setMessageConverter(container.getMessageConverter());
        shadowContainer.setRocketMQListener(container.getRocketMQListener());
        shadowContainer.setRocketMQReplyListener(container.getRocketMQReplyListener());

        // annotation override
        shadowContainer.setSelectorExpression(container.getSelectorExpression());
        shadowContainer.setTlsEnable(container.getTlsEnable());
        shadowContainer.setNamespace(container.getNamespace());

        return shadowContainer;
    }

    private RocketMQMessageListener copyListener(RocketMQMessageListener listener) {
        return new ShadowRocketMQMessageListener(listener);
    }

    private static class ShadowRocketMQMessageListener implements RocketMQMessageListener {

        private final RocketMQMessageListener listener;

        public ShadowRocketMQMessageListener(RocketMQMessageListener listener) {
            this.listener = listener;
        }

        @Override
        public Class<? extends Annotation> annotationType() {
            return listener.annotationType();
        }

        @Override
        public String consumerGroup() {
            return ShadowConstants.addShadowPrefix(listener.consumerGroup());
        }

        @Override
        public String topic() {
            return ShadowConstants.addShadowPrefix(listener.topic());
        }

        @Override
        public SelectorType selectorType() {
            return listener.selectorType();
        }

        @Override
        public String selectorExpression() {
            return listener.selectorExpression();
        }

        @Override
        public ConsumeMode consumeMode() {
            return listener.consumeMode();
        }

        @Override
        public MessageModel messageModel() {
            return listener.messageModel();
        }

        @Override
        public int consumeThreadMax() {
            return listener.consumeThreadMax();
        }

        @Override
        public int consumeThreadNumber() {
            return listener.consumeThreadNumber();
        }

        @Override
        public int maxReconsumeTimes() {
            return listener.maxReconsumeTimes();
        }

        @Override
        public long consumeTimeout() {
            return listener.consumeTimeout();
        }

        @Override
        public int replyTimeout() {
            return listener.replyTimeout();
        }

        @Override
        public String accessKey() {
            return listener.accessKey();
        }

        @Override
        public String secretKey() {
            return listener.secretKey();
        }

        @Override
        public boolean enableMsgTrace() {
            return listener.enableMsgTrace();
        }

        @Override
        public String customizedTraceTopic() {
            return listener.customizedTraceTopic();
        }

        @Override
        public String nameServer() {
            return listener.nameServer();
        }

        @Override
        public String accessChannel() {
            return listener.accessChannel();
        }

        @Override
        public String tlsEnable() {
            return listener.tlsEnable();
        }

        @Override
        public String namespace() {
            return listener.namespace();
        }

        @Override
        public int delayLevelWhenNextConsume() {
            return listener.delayLevelWhenNextConsume();
        }

        @Override
        public int suspendCurrentQueueTimeMillis() {
            return listener.suspendCurrentQueueTimeMillis();
        }

        @Override
        public int awaitTerminationMillisWhenShutdown() {
            return listener.awaitTerminationMillisWhenShutdown();
        }

        @Override
        public String instanceName() {
            return ShadowConstants.addShadowPrefix(listener.instanceName());
        }
    }
}
