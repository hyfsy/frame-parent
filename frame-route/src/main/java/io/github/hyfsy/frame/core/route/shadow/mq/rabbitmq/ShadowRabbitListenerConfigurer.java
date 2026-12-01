package io.github.hyfsy.frame.core.route.shadow.mq.rabbitmq;

import io.github.hyfsy.frame.common.enhance.EnhanceBehavior;
import io.github.hyfsy.frame.common.enhance.Invocation;
import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.common.reflect.Reflect;
import org.springframework.amqp.core.AnonymousQueue;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerEndpoint;
import org.springframework.amqp.rabbit.listener.*;
import org.springframework.amqp.rabbit.listener.api.RabbitListenerErrorHandler;
import org.springframework.messaging.handler.annotation.support.MessageHandlerMethodFactory;
import org.springframework.util.StringUtils;

import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class ShadowRabbitListenerConfigurer implements EnhanceBehavior {

    private final List<ShadowEndpointDescriptor> shadowEndpointDescriptors = new CopyOnWriteArrayList<>();

    @Override
    public Object invoke(Invocation invocation) throws Throwable {
        Object result = invocation.invoke();
        Object[] args = invocation.getArgs();
        Object arg = args[0];
        args[0] = copyEndpoint((AbstractRabbitListenerEndpoint) args[0]);
        invocation.invoke();
        shadowEndpointDescriptors.add(new ShadowEndpointDescriptor((RabbitListenerEndpoint) args[0], (RabbitListenerContainerFactory<?>) args[1]));
        args[0] = arg;
        return result;
    }

    private RabbitListenerEndpoint copyEndpoint(AbstractRabbitListenerEndpoint endpoint) {
        if (endpoint instanceof AbstractRabbitListenerEndpoint) {
            Reflect reflect = Reflect.on(endpoint);
            AbstractRabbitListenerEndpoint shadowEndpoint = null;
            if (endpoint instanceof MultiMethodRabbitListenerEndpoint) {
                List<Method> methods = reflect.get("methods");
                Method defaultMethod = reflect.get("defaultMethod");
                shadowEndpoint = new MultiMethodRabbitListenerEndpoint(methods, defaultMethod, null);
            }
            else {
                shadowEndpoint = Reflect.on(endpoint.getClass()).create();;
            }
            shadowEndpoint.setId(ShadowConstants.addShadowPrefix(endpoint.getId()));
            shadowEndpoint.setQueues(copyQueues(endpoint.getQueues()));
            shadowEndpoint.setQueueNames(copyQueueNames(endpoint.getQueueNames()));
            shadowEndpoint.setExclusive(endpoint.isExclusive());
            shadowEndpoint.setPriority(endpoint.getPriority());
            shadowEndpoint.setConcurrency(endpoint.getConcurrency());
            shadowEndpoint.setAdmin(endpoint.getAdmin());
            shadowEndpoint.setBeanFactory(reflect.call("getBeanFactory").get());
            String group = endpoint.getGroup();
            if (StringUtils.hasText(group) && ShadowConstants.shadowSpringRabbitMQGroup) {
                group = ShadowConstants.addShadowPrefix(group);
            }
            shadowEndpoint.setGroup(group);
            shadowEndpoint.setAutoStartup(endpoint.getAutoStartup());
            shadowEndpoint.setMessageConverter(endpoint.getMessageConverter());
            if (endpoint instanceof MethodRabbitListenerEndpoint) {
                MethodRabbitListenerEndpoint mrle = (MethodRabbitListenerEndpoint) endpoint;
                MethodRabbitListenerEndpoint smrle = (MethodRabbitListenerEndpoint) shadowEndpoint;
                smrle.setBean(mrle.getBean());
                smrle.setMethod(mrle.getMethod());
                MessageHandlerMethodFactory messageHandlerMethodFactory = reflect.get("messageHandlerMethodFactory");
                boolean returnExceptions = reflect.get("returnExceptions");
                RabbitListenerErrorHandler rabbitListenerErrorHandler = reflect.get("errorHandler");
                smrle.setMessageHandlerMethodFactory(messageHandlerMethodFactory);
                smrle.setReturnExceptions(returnExceptions);
                smrle.setErrorHandler(rabbitListenerErrorHandler);
                if (endpoint instanceof MultiMethodRabbitListenerEndpoint) {
                    boolean validatorExist = reflect.existField("validator");
                    if (validatorExist) {
                        reflect.copyTo(shadowEndpoint, "validator");
                    }
                }
            }
            else if(endpoint instanceof SimpleRabbitListenerEndpoint) {
                SimpleRabbitListenerEndpoint srle = (SimpleRabbitListenerEndpoint) endpoint;
                SimpleRabbitListenerEndpoint ssrle = (SimpleRabbitListenerEndpoint) shadowEndpoint;
                ssrle.setMessageListener(srle.getMessageListener());
            }
            return shadowEndpoint;
        }
        return null;
    }

    private Queue[] copyQueues(Collection<Queue> queues) {
        Queue[] shadowQueues = new Queue[queues.size()];
        int i = 0;
        for (Queue queue : queues) {
            Queue shadowQueue = null;
            if (queue instanceof AnonymousQueue) {
                shadowQueue = new AnonymousQueue(queue.getArguments());
            }
            else {
                shadowQueue = new Queue(queue.getName(), queue.isDurable(), queue.isExclusive(), queue.isAutoDelete(), queue.getArguments());
            }
            shadowQueues[i] = shadowQueue;
            i++;
        }
        return shadowQueues;
    }

    private String[] copyQueueNames(Collection<String> queueNames) {
        return queueNames.stream().map(ShadowConstants::addShadowPrefix).toArray(String[]::new);
    }

    private static class ShadowEndpointDescriptor {

        private RabbitListenerEndpoint endpoint;
        private RabbitListenerContainerFactory<?> factory;

        public ShadowEndpointDescriptor(RabbitListenerEndpoint endpoint, RabbitListenerContainerFactory<?> factory) {
            this.endpoint = endpoint;
            this.factory = factory;
        }

        public RabbitListenerEndpoint getEndpoint() {
            return endpoint;
        }

        public RabbitListenerContainerFactory<?> getFactory() {
            return factory;
        }
    }

}
