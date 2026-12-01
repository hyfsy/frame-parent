
package io.github.hyfsy.frame.message.rabbitmq;

import java.io.UnsupportedEncodingException;
import java.lang.reflect.Type;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.util.MimeTypeUtils;

// JSONObject
public class CompositeJackson2JsonMessageConverter extends Jackson2JsonMessageConverter {

    @Override
    protected Message createMessage(Object objectToConvert, MessageProperties messageProperties, Type genericType)
        throws MessageConversionException {

        messageProperties.setContentEncoding(getDefaultCharset());

        if (byte[].class.isAssignableFrom(objectToConvert.getClass())) {
            messageProperties
                .setContentType(MimeTypeUtils.parseMimeType(MessageProperties.CONTENT_TYPE_BYTES).toString());
            return new Message((byte[])objectToConvert, messageProperties);
        } else if (String.class.isAssignableFrom(objectToConvert.getClass())) {
            try {
                messageProperties
                    .setContentType(MimeTypeUtils.parseMimeType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN).toString());
                return new Message(((String)objectToConvert).getBytes(getDefaultCharset()), messageProperties);
            } catch (UnsupportedEncodingException e) {
                throw new MessageConversionException("Failed to convert Message content", e);
            }
        } else {
            return super.createMessage(objectToConvert, messageProperties, genericType);
        }
    }

    @Override
    public Object fromMessage(Message message, Object conversionHint) throws MessageConversionException {
        String contentType = message.getMessageProperties().getContentType();
        if (MimeTypeUtils.parseMimeType(MessageProperties.CONTENT_TYPE_BYTES).toString().equals(contentType)) {
            return message.getBody();
        } else if (MimeTypeUtils.parseMimeType(MessageProperties.CONTENT_TYPE_TEXT_PLAIN).toString()
            .equals(contentType)) {
            String encoding = message.getMessageProperties().getContentEncoding();
            if (encoding == null) {
                encoding = getDefaultCharset();
            }
            try {
                return new String(message.getBody(), encoding);
            } catch (UnsupportedEncodingException e) {
                throw new MessageConversionException("Failed to convert Message content", e);
            }
        } else {
            return super.fromMessage(message, conversionHint);
        }
    }
}
