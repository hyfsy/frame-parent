
package io.github.hyfsy.frame.message;

import org.springframework.messaging.Message;
import org.springframework.messaging.converter.*;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class MessageConverterUtil {

    private final MessageConverter messageConverter;

    public MessageConverterUtil(MessageConverter messageConverter) {
        this.messageConverter = messageConverter;
    }

    @SuppressWarnings("unchecked")
    public <T> T convertPayload(Message<?> message) {
        Class<?> messageType = null;
        String hintMessageType = message.getHeaders().get(MessageConstants.X_MESSAGE_CLASS, String.class);
        if (hintMessageType != null) {
            try {
                messageType = Class.forName(hintMessageType);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Message type not found: " + hintMessageType);
            }
        }

        if (Objects.equals(messageType, String.class)) {
            return (T)new String((byte[])message.getPayload(), StandardCharsets.UTF_8);
        } else {
            try {
                if (messageType == null) {
                    return (T)this.messageConverter.fromMessage(message, message.getPayload().getClass());
                } else {
                    return (T)this.messageConverter.fromMessage(message, messageType);
                }
            } catch (Exception e) {
                throw new RuntimeException("cannot convert message '" + message.getPayload() + "' to " + messageType,
                    e);
            }
        }
    }
}
