
package io.github.hyfsy.frame.core.route.governance.message.rabbitmq;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;

/**
 * TODO 路由怎么搞？
 */
public class RouteMessageRecover implements MessageRecoverer {

    @Override
    public void recover(Message message, Throwable cause) {
        if (cause instanceof RouteMessageRequeueException) {

        }
    }
}
