
package io.github.hyfsy.frame.message.rabbitmq;

import io.github.hyfsy.frame.message.rabbitmq.util.RabbitUtil;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.AmqpHeaders;

import io.github.hyfsy.frame.message.MessageBuilder;
import io.github.hyfsy.frame.message.MessageInterceptor;
import org.springframework.beans.factory.InitializingBean;

public class DelayedMessageInterceptor implements MessageInterceptor, InitializingBean {

    private final RabbitMessageProperties properties;
    private final Exchange rootExchange;
    private final AmqpAdmin admin;

    public DelayedMessageInterceptor(RabbitMessageProperties properties, Exchange rootExchange, AmqpAdmin amqpAdmin) {
        this.properties = properties;
        this.rootExchange = rootExchange;
        this.admin = new FastDeclareAmqpAdmin(amqpAdmin);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        initDlxPluginTopology();
    }

    @Override
    public void intercept(MessageBuilder builder) {

        Long delayMillis = builder.getHeader(RabbitMQConstants.ExtHeader.DELAY, Long.class);
        if (delayMillis == null) {
            return;
        }

        String topic = builder.getTopic();
        String type = builder.getType();
        builder.getHeaders().put(RabbitMQConstants.ExtHeader.REAL_TOPIC, topic);
        builder.getHeaders().put(RabbitMQConstants.ExtHeader.REAL_TYPE, type);

        // 需配合插件
        // https://github.com/rabbitmq/rabbitmq-delayed-message-exchange
        // demo/q1 -> demo.delay/q1 -> demo -> demo/q1
        if (properties.isDelayedPluginEnabled()) {
            builder.getHeaders().put(RabbitMQConstants.ExtHeader.RETURNS_IGNORE, true); // 延迟交换机无return
            builder.getHeaders().put(AmqpHeaders.DELAY, Math.toIntExact(delayMillis));
            builder.setTopic(RabbitUtil.getDelayTopic(topic));
        }
        // 创建队列并指定args: x-dead-letter-exchange / x-dead-letter-routing-key
        // https://www.rabbitmq.com/dlx.html
        // demo/q1 -> demo/demo.delay.q1 -> demo -> demo/q1
        else {
            builder.getHeaders().put(AmqpHeaders.EXPIRATION, String.valueOf(delayMillis));
            builder.setType(RabbitUtil.getDelayMessageType(properties.getRootExchangeName(), type));
            initDlxTopology(type, builder.getType());
        }

    }

    private void initDlxPluginTopology() {
        if (properties.isDelayedPluginEnabled()) {
            String delayExchangeName = RabbitUtil.getDelayTopic(rootExchange.getName());
            CustomExchange delayExchange = new CustomExchange(delayExchangeName, "x-delayed-message");
            delayExchange.getArguments().put("x-delayed-type", "topic");
            Binding delayExchangeBinding = BindingBuilder.bind(rootExchange).to(delayExchange).with("#").noargs();
            admin.declareExchange(delayExchange);
            admin.declareBinding(delayExchangeBinding);
        }
    }

    private void initDlxTopology(String queueName, String delayQueueName) {
        Queue delayQueue = new Queue(delayQueueName);
        delayQueue.getArguments().put("x-dead-letter-exchange", properties.getRootExchangeName());
        delayQueue.getArguments().put("x-dead-letter-routing-key", queueName);
        admin.declareQueue(delayQueue);
        Binding delayQueueBinding =
            BindingBuilder.bind(delayQueue).to(rootExchange).with(delayQueue.getName()).noargs();
        admin.declareBinding(delayQueueBinding);
    }
}
