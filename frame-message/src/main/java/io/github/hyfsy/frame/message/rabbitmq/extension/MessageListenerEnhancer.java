
package io.github.hyfsy.frame.message.rabbitmq.extension;

import com.rabbitmq.client.Channel;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;

/**
 * AbstractMessageListenerContainer.ContainerDelegate
 * <p>
 * void invokeListener(Channel channel, Message message);
 */
public interface MessageListenerEnhancer {

    Object invoke(Channel channel, Message message, MethodInvocation invocation) throws Throwable;

}
