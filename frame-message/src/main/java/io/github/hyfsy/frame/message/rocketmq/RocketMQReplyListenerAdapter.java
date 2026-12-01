
package io.github.hyfsy.frame.message.rocketmq;

import io.github.hyfsy.frame.message.listener.MQReplyMessageListener;
import org.apache.rocketmq.spring.core.RocketMQReplyListener;

public class RocketMQReplyListenerAdapter<T, R> extends AbstractRocketMQListenerAdapter<MQReplyMessageListener<T, R>>
    implements RocketMQReplyListener<T, R> {

    public RocketMQReplyListenerAdapter(MQReplyMessageListener<T, R> listener) {
        super(listener);
    }

    @Override
    public R onMessage(T message) {
        return listener.onMessage(message);
    }
}
