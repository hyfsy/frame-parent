
package io.github.hyfsy.frame.core.route.message.rabbitmq;

import io.github.hyfsy.frame.core.route.RouteDataBinder;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;

import com.rabbitmq.client.Channel;

public class RouteMessageListenerProxy implements MessageListenerProxy {

    @Override
    public Object invoke(Channel channel, Message message, MethodInvocation invocation) throws Throwable {
        RouteDataBinder.bind(k -> (String)message.getMessageProperties().getHeaders().get(k));
        try {
            return invocation.proceed();
        } finally {
            RouteDataBinder.unbind();
        }
    }
}
