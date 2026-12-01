
package io.github.hyfsy.frame.message.rabbitmq.extension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.aopalliance.aop.Advice;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.config.AbstractRabbitListenerContainerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

import com.rabbitmq.client.Channel;

/**
 * AbstractMessageListenerContainer.ContainerDelegate
 * <p>
 * void invokeListener(Channel channel, Message message);
 */
public class MessageListenerContainerEnhancer implements BeanPostProcessor, ApplicationContextAware {

    private ApplicationContext context;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof AbstractRabbitListenerContainerFactory) {
            AbstractRabbitListenerContainerFactory<?> factory = (AbstractRabbitListenerContainerFactory<?>)bean;
            Advice[] adviceChain = factory.getAdviceChain();
            Map<String, MessageListenerEnhancer> beanMap = context.getBeansOfType(MessageListenerEnhancer.class);
            List<MessageListenerEnhancer> messageListenerProxies = new ArrayList<>(beanMap.values());
            int originSize = adviceChain == null ? 0 : adviceChain.length;
            int adviceSize = messageListenerProxies.size();
            if (adviceChain == null) {
                adviceChain = new Advice[adviceSize];
            } else {
                Advice[] newAdviceChain = new Advice[adviceChain.length + adviceSize];
                System.arraycopy(adviceChain, 0, newAdviceChain, 0, adviceChain.length);
                adviceChain = newAdviceChain;
            }
            for (int i = 0; i < adviceSize; i++) {
                adviceChain[originSize + i] = new ProxyListenerMethodInterceptor(messageListenerProxies.get(i));
            }
            factory.setAdviceChain(adviceChain);
        }

        return bean;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    private static class ProxyListenerMethodInterceptor implements MethodInterceptor {

        private final MessageListenerEnhancer proxy;

        public ProxyListenerMethodInterceptor(MessageListenerEnhancer proxy) {
            this.proxy = proxy;
        }

        @Override
        public Object invoke(MethodInvocation invocation) throws Throwable {
            Channel channel = (Channel)invocation.getArguments()[0];
            Message message = (Message)invocation.getArguments()[1];
            return proxy.invoke(channel, message, invocation);
        }
    }
}
