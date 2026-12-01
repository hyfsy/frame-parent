
package io.github.hyfsy.frame.message.rabbitmq.extension;

import io.github.hyfsy.frame.message.Loggers;
import com.rabbitmq.client.Channel;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.amqp.core.Message;

public class LogMessageListenerEnhancer implements MessageListenerEnhancer {
    @Override
    public Object invoke(Channel channel, Message message, MethodInvocation invocation) throws Throwable {
        try {
            return invocation.proceed();
        } catch (Throwable e) {
            // 异常通过recover被吞了，改为此处打印
            Loggers.MESSAGE.error("listener proceed error, message: {}", message, e);
            throw e;
        }
    }
}
