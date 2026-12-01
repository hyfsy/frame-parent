
package io.github.hyfsy.frame.core.route.message.rocketmq;

import java.lang.reflect.Field;

import org.apache.rocketmq.client.consumer.DefaultLitePullConsumer;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.hook.*;
import org.apache.rocketmq.client.impl.consumer.DefaultLitePullConsumerImpl;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ReflectionUtils;

public class RocketMQHookInjector implements RocketMQDomainModelOperator {

    // producer
    @Autowired
    protected ObjectProvider<CheckForbiddenHook> checkForbiddenHookList;
    @Autowired
    protected ObjectProvider<SendMessageHook> sendMessageHookList;
    @Autowired
    protected ObjectProvider<EndTransactionHook> endTransactionHookList;

    // consumer
    @Autowired
    protected ObjectProvider<FilterMessageHook> filterMessageHookList;
    @Autowired
    protected ObjectProvider<ConsumeMessageHook> consumeMessageHookList;

    @Override
    public void operate(DefaultMQProducer defaultMQProducer) {
        for (CheckForbiddenHook checkForbiddenHook : checkForbiddenHookList) {
            defaultMQProducer.getDefaultMQProducerImpl().registerCheckForbiddenHook(checkForbiddenHook);
        }
        for (SendMessageHook sendMessageHook : sendMessageHookList) {
            defaultMQProducer.getDefaultMQProducerImpl().registerSendMessageHook(sendMessageHook);
        }
        for (EndTransactionHook endTransactionHook : endTransactionHookList) {
            defaultMQProducer.getDefaultMQProducerImpl().registerEndTransactionHook(endTransactionHook);
        }
    }

    @Override
    public void operate(DefaultMQPushConsumer defaultMQPushConsumer) {
        for (FilterMessageHook filterMessageHook : filterMessageHookList) {
            defaultMQPushConsumer.getDefaultMQPushConsumerImpl().registerFilterMessageHook(filterMessageHook);
        }
        for (ConsumeMessageHook consumeMessageHook : consumeMessageHookList) {
            defaultMQPushConsumer.getDefaultMQPushConsumerImpl().registerConsumeMessageHook(consumeMessageHook);
        }
    }

    @Override
    public void operate(DefaultLitePullConsumer defaultLitePullConsumer) {
        Field defaultLitePullConsumerImplField =
            ReflectionUtils.findField(DefaultLitePullConsumer.class, "defaultLitePullConsumerImpl");
        if (defaultLitePullConsumerImplField != null) {
            ReflectionUtils.makeAccessible(defaultLitePullConsumerImplField);
            DefaultLitePullConsumerImpl defaultLitePullConsumerImpl = (DefaultLitePullConsumerImpl)ReflectionUtils
                .getField(defaultLitePullConsumerImplField, defaultLitePullConsumer);
            if (defaultLitePullConsumerImpl != null) {
                for (ConsumeMessageHook consumeMessageHook : consumeMessageHookList) {
                    // TODO 对象内有filterMessageHookList变量，但没有方法添加
                    defaultLitePullConsumerImpl.registerConsumeMessageHook(consumeMessageHook);
                }
            }
        }
    }
}
