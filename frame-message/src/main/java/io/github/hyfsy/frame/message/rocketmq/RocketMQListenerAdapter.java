
package io.github.hyfsy.frame.message.rocketmq;

import io.github.hyfsy.frame.message.listener.MQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;

public class RocketMQListenerAdapter<T> extends AbstractRocketMQListenerAdapter<MQMessageListener<T>>
    implements RocketMQListener<T> {

    public RocketMQListenerAdapter(MQMessageListener<T> listener) {
        super(listener);
    }

    @Override
    public void onMessage(T message) {
        listener.onMessage(message);
    }
}
