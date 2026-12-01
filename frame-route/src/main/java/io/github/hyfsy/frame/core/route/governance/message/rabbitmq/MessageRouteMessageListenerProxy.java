
package io.github.hyfsy.frame.core.route.governance.message.rabbitmq;

import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import io.github.hyfsy.frame.core.route.message.rabbitmq.MessageListenerProxy;
import com.rabbitmq.client.Channel;

public class MessageRouteMessageListenerProxy implements MessageListenerProxy {

    private final RabbitMQMessageFlowManager rmqMessageFlowManager;
    private RabbitTemplate rabbitTemplate;

    public MessageRouteMessageListenerProxy(RabbitMQMessageFlowManager rmqMessageFlowManager) {
        this.rmqMessageFlowManager = rmqMessageFlowManager;
    }

    @Override
    public Object invoke(Channel channel, Message message, MethodInvocation invocation) throws Throwable {
        boolean b = rmqMessageFlowManager.clientFilter(message);
        // ignore confirms/returns
        // rabbitTemplate.send(message.getMessageProperties().getReceivedExchange(),
        //     message.getMessageProperties().getReceivedRoutingKey(), message);
        return invocation.proceed();
    }
}
