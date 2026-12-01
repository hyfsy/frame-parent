
package io.github.hyfsy.frame.core.route.message.rabbitmq;

import com.rabbitmq.client.Channel;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;

public interface MessageListenerProxy {

    Object invoke(Channel channel, Message message, MethodInvocation invocation) throws Throwable;

}
