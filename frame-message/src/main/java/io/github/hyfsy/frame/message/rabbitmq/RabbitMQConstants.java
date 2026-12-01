
package io.github.hyfsy.frame.message.rabbitmq;

import io.github.hyfsy.frame.common.constant.FrameConstants;

public class RabbitMQConstants {

    public static final String CONNECTION_FACTORY_BEAN_NAME = "rabbitConnectionFactory";
    public static final String AMQP_ADMIN_BEAN_NAME = "amqpAdmin";
    public static final String RABBIT_TEMPLATE_BEAN_NAME = "rabbitTemplate";

    public static final String ROOT_EXCHANGE_BEAN_NAME = "rootExchange";
    @Deprecated
    public static final String RECOVER_DECLARABLE_BEAN_NAME = "recoverDeclarable";
    public static final String RECOVER_QUEUE_BEAN_NAME = "recoverQueue";
    public static final String RECOVER_QUEUE_BINDING_BEAN_NAME = "recoverQueueBinding";

    public static final String ROOT_EXCHANGE_NAME_PROPERTY =
        FrameConstants.PROPERTY_PREFIX + ".message.rabbitmq.root-exchange-name";
    public static final String RECOVER_ROUTING_KEY_PROPERTY =
        FrameConstants.PROPERTY_PREFIX + ".message.rabbitmq.recover-routing-key";

    public static final int DEFAULT_CONFIRMS_TIMEOUT_MILLIS = 10000;
    public static final String DEFAULT_RECOVER_ROUTING_KEY = "recover";
    // 默认禁用，兼容没有插件的情况，需要则自行手动开启
    public static final boolean DEFAULT_DELAYED_PLUGIN_ENABLED = false;

    public static class ExtHeader {
        public static final String DELAY = "delay";
        public static final String RETURNS_IGNORE = "returns_ignore";
        public static final String CONFIRMS_IGNORE = "confirms_ignore";
        public static final String REAL_TOPIC = "real_topic";
        public static final String REAL_TYPE = "real_type";
    }

}
