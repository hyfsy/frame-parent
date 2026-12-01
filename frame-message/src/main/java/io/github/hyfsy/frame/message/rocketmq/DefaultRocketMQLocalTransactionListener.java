
package io.github.hyfsy.frame.message.rocketmq;

import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.springframework.messaging.converter.MessageConverter;

@RocketMQTransactionListener
public class DefaultRocketMQLocalTransactionListener extends AbstractRocketMQLocalTransactionListener {

    public DefaultRocketMQLocalTransactionListener(MessageTransactionProcessorRegistry registry, MessageConverter converter) {
        super(registry, converter);
    }
}
