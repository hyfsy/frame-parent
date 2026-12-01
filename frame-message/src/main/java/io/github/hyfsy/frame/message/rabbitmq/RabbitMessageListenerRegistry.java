
package io.github.hyfsy.frame.message.rabbitmq;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.amqp.rabbit.annotation.RabbitListenerAnnotationBeanPostProcessor;
import org.springframework.amqp.rabbit.annotation.RabbitListenerConfigurer;
import org.springframework.amqp.rabbit.config.RabbitListenerConfigUtils;
import org.springframework.amqp.rabbit.listener.*;
import org.springframework.amqp.rabbit.listener.adapter.MessagingMessageListenerAdapter;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.Ordered;
import org.springframework.core.env.Environment;
import org.springframework.messaging.handler.annotation.support.MessageHandlerMethodFactory;
import org.springframework.messaging.handler.invocation.InvocableHandlerMethod;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.message.listener.MQListenerRegistry;
import io.github.hyfsy.frame.message.listener.MQMessageListener;
import io.github.hyfsy.frame.message.listener.MQReplyMessageListener;
import io.github.hyfsy.frame.message.listener.MessageListener;

public class RabbitMessageListenerRegistry
    implements MQListenerRegistry, RabbitListenerConfigurer, EnvironmentAware, BeanFactoryAware, Ordered {

    private List<MQListenerEndpointDescriptor> endpointDescriptors = new ArrayList<>();

    private final AtomicInteger counter = new AtomicInteger();

    private BeanFactory beanFactory;
    private Environment environment;

    private RabbitListenerEndpointRegistrar registrar;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    @Override
    public <T> void register(String beanName, MQMessageListener<T> listener, MessageListener ann,
        AnnotatedElement annotatedElement) {
        MQListenerEndpointDescriptor descriptor = new MQListenerEndpointDescriptor(beanName, listener, ann, annotatedElement);
        if (this.registrar == null) {
            this.endpointDescriptors.add(descriptor);
        }
        else {
            doRegister(this.registrar, descriptor);
        }
    }

    @Override
    public <T, R> void register(String beanName, MQReplyMessageListener<T, R> listener, MessageListener ann,
        AnnotatedElement annotatedElement) {
        MQListenerEndpointDescriptor descriptor = new MQListenerEndpointDescriptor(beanName, listener, ann, annotatedElement);
        if (this.registrar == null) {
            this.endpointDescriptors.add(descriptor);
        }
        else {
            doRegister(this.registrar, descriptor);
        }
    }

    @Override
    public void configureRabbitListeners(RabbitListenerEndpointRegistrar registrar) {
        this.registrar  = registrar;
        for (MQListenerEndpointDescriptor descriptor : endpointDescriptors) {
            doRegister(registrar, descriptor);
        }
    }

    @Override
    public int getOrder() {
        return 0;
    }

    private void doRegister(RabbitListenerEndpointRegistrar registrar, MQListenerEndpointDescriptor descriptor) {
        if (registrar == null || descriptor == null) {
            return;
        }
        MessageHandlerMethodFactory messageHandlerMethodFactory = getMessageHandlerMethodFactory();
        InstanceRabbitListenerEndpoint endpoint = new InstanceRabbitListenerEndpoint();
        endpoint.setId(RabbitMessageListenerRegistry.class.getName() + "#" + this.counter.getAndIncrement());
        endpoint.setBean(descriptor.isReply() ? descriptor.replyListener : descriptor.listener);
        endpoint.setMessageHandlerMethodFactory(messageHandlerMethodFactory);
        String queueName = environment.resolvePlaceholders(descriptor.ann.type());
        endpoint.setQueueNames(environment.resolvePlaceholders(queueName));
        endpoint.setBeanFactory(this.beanFactory);
        // registrar.registerEndpoint(endpoint);
        RabbitListenerEndpointRegistrarFixer.registerEndpoint(registrar, endpoint, null);
    }

    private MessageHandlerMethodFactory getMessageHandlerMethodFactory() {
        try {
            Object processor =
                beanFactory.getBean(RabbitListenerConfigUtils.RABBIT_LISTENER_ANNOTATION_PROCESSOR_BEAN_NAME);
            Field field = ReflectionUtils.findField(RabbitListenerAnnotationBeanPostProcessor.class,
                "messageHandlerMethodFactory");
            MessageHandlerMethodFactory messageHandlerMethodFactory =
                (MessageHandlerMethodFactory)ReflectionUtils.getField(field, processor);
            if (messageHandlerMethodFactory != null) {
                return messageHandlerMethodFactory;
            }
        } catch (Exception ignored) {
        }
        return new NoOpMessageHandlerMethodFactory();
    }

    private static class MQListenerEndpointDescriptor {
        private String beanName;
        private MQMessageListener<?> listener;
        private MQReplyMessageListener<?, ?> replyListener;
        private MessageListener ann;
        private AnnotatedElement annotatedElement;

        public MQListenerEndpointDescriptor(String beanName, MQMessageListener<?> listener, MessageListener ann,
            AnnotatedElement annotatedElement) {
            this.beanName = beanName;
            this.listener = listener;
            this.ann = ann;
            this.annotatedElement = annotatedElement;
        }

        public MQListenerEndpointDescriptor(String beanName, MQReplyMessageListener<?, ?> replyListener,
            MessageListener ann, AnnotatedElement annotatedElement) {
            this.beanName = beanName;
            this.replyListener = replyListener;
            this.ann = ann;
            this.annotatedElement = annotatedElement;
        }

        public boolean isReply() {
            return this.replyListener != null;
        }
    }

    private static class NoOpMessageHandlerMethodFactory implements MessageHandlerMethodFactory {

        @Override
        public InvocableHandlerMethod createInvocableHandlerMethod(Object bean, Method method) {
            return null;
        }
    }

    private static class InstanceRabbitListenerEndpoint extends MethodRabbitListenerEndpoint {

        @Override
        protected MessagingMessageListenerAdapter createMessageListenerInstance() {
            return new InstanceMessagingMessageListenerAdapter(getBean(), false, null);
        }
    }
}
