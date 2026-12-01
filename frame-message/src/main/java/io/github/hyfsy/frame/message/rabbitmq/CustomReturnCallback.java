
package io.github.hyfsy.frame.message.rabbitmq;

import io.github.hyfsy.frame.message.rabbitmq.util.RabbitUtil;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import io.github.hyfsy.frame.message.Loggers;

/**
 * 标记忽略处理
 */
public class CustomReturnCallback implements RabbitTemplate.ReturnCallback {

    @Override
    public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {
        boolean returnsIgnore = RabbitUtil.returnsCheckIgnored(message);
        if (!returnsIgnore) {
            Loggers.MESSAGE.warn("[returnedMessage={}, replyCode={}, replyText={}, exchange={}, routingKey={}]",
                message, replyCode, replyText, exchange, routingKey);
        }
    }
}
