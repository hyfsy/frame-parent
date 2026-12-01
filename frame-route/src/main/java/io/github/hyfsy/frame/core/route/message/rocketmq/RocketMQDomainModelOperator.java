
package io.github.hyfsy.frame.core.route.message.rocketmq;

import org.apache.rocketmq.client.consumer.DefaultLitePullConsumer;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.producer.DefaultMQProducer;

public interface RocketMQDomainModelOperator {

    void operate(DefaultMQProducer defaultMQProducer);

    void operate(DefaultMQPushConsumer defaultMQPushConsumer);

    void operate(DefaultLitePullConsumer defaultLitePullConsumer);

}
