
package io.github.hyfsy.frame.message.rabbitmq.util;

import io.github.hyfsy.frame.message.rabbitmq.RabbitMQConstants;
import io.github.hyfsy.frame.message.rabbitmq.RabbitMessageProperties;
import io.github.hyfsy.frame.message.rabbitmq.RabbitMessagePropertiesEnvironmentPostProcessor;
import org.springframework.amqp.core.Message;

public class RabbitUtil {

    /**
     * @see RabbitMessageProperties#getRootExchangeName
     * @see RabbitMessagePropertiesEnvironmentPostProcessor#setRootExchangeNameToRabbitUtil
     */
    private static String ROOT_EXCHANGE_NAME = "";

    public static String getRootExchangeName() {
        return ROOT_EXCHANGE_NAME;
    }

    public static String getDelayTopic(String exchangeName) {
        return exchangeName + ".delay";
    }

    public static String getDelayMessageType(String exchangeName, String messageType) {
        return exchangeName + ".delay." + messageType;
    }

    public static boolean returnsCheckIgnored(Message message) {
        if (message == null) {
            return true;
        }
        Boolean returnsIgnored =
            (Boolean)message.getMessageProperties().getHeaders().get(RabbitMQConstants.ExtHeader.RETURNS_IGNORE);
        return returnsIgnored != null && returnsIgnored;
    }

    public static boolean confirmsCheckIgnored(Message message) {
        if (message == null) {
            return true;
        }
        Boolean confirmsIgnored =
            (Boolean)message.getMessageProperties().getHeaders().get(RabbitMQConstants.ExtHeader.CONFIRMS_IGNORE);
        return confirmsIgnored != null && confirmsIgnored;
    }
}
