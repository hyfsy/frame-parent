
package io.github.hyfsy.frame.message.rabbitmq;

import java.lang.reflect.Constructor;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.listener.adapter.InvocationResult;
import org.springframework.amqp.rabbit.listener.adapter.MessagingMessageListenerAdapter;
import org.springframework.amqp.rabbit.listener.adapter.ReplyFailureException;
import org.springframework.amqp.rabbit.listener.api.RabbitListenerErrorHandler;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.amqp.support.converter.AbstractJavaTypeMapper;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessagingMessageConverter;
import org.springframework.beans.BeanUtils;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.converter.MessageConverter;
import org.springframework.messaging.converter.SmartMessageConverter;
import org.springframework.messaging.support.ErrorMessage;
import org.springframework.messaging.support.GenericMessage;
import org.springframework.remoting.support.RemoteInvocationResult;
import org.springframework.util.ClassUtils;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.message.MessageBuilder;
import io.github.hyfsy.frame.message.listener.ListenerInfoAware;
import io.github.hyfsy.frame.message.listener.MQMessageListener;
import io.github.hyfsy.frame.message.listener.MQReplyMessageListener;
import io.github.hyfsy.frame.message.rabbitmq.exception.ListenerExecutionFailedException;
import com.rabbitmq.client.Channel;

/**
 * TODO 重构
 */
public class InstanceMessagingMessageListenerAdapter extends MessagingMessageListenerAdapter {

    private final MessageConverter messageConverter = new RabbitMQMessageConverter().getMessageConverter();
    private final MessagingMessageConverterAdapter messagingMessageConverterAdapter;
    private final RabbitListenerErrorHandler errorHandler;
    private final boolean returnExceptions;
    private final Object listener;

    public InstanceMessagingMessageListenerAdapter(Object bean, boolean returnExceptions,
        RabbitListenerErrorHandler errorHandler) {
        super(bean, null, returnExceptions, errorHandler);
        this.messagingMessageConverterAdapter = new MessagingMessageConverterAdapter(bean);
        this.listener = bean;
        this.errorHandler = errorHandler;
        this.returnExceptions = returnExceptions;
    }

    @Override
    public void onMessage(Message amqpMessage, Channel channel) throws Exception {

        org.springframework.messaging.Message<?> message = toMessagingMessage(amqpMessage);

        if (logger.isDebugEnabled()) {
            logger.debug("Processing [" + message + "]");
        }

        Object args = argumentResolve(amqpMessage, message);

        InvocationResult result = null;
        try {
            result = invokeHandler(amqpMessage, channel, message, args);
            if (result.getReturnValue() != null) {
                handleResult(result, amqpMessage, channel, message);
            } else {
                logger.trace("No result object given - no result to handle");
            }
        } catch (ListenerExecutionFailedException compatibleException) {
            // 改了这里
            Exception e = compatibleException;
            Class<?> exceptionClass = e.getClass();
            if (ClassUtils.isPresent(
                "org.springframework.amqp.rabbit.listener.exception.ListenerExecutionFailedException", null)) {
                exceptionClass = ClassUtils.forName(
                    "org.springframework.amqp.rabbit.listener.exception.ListenerExecutionFailedException", null);
                e = (Exception)BeanUtils.instantiateClass(
                    exceptionClass.getConstructor(String.class, Throwable.class, Message.class),
                    compatibleException.getMessage(), compatibleException.getCause(),
                    compatibleException.getFailedMessage());
            } else if (ClassUtils.isPresent("org.springframework.amqp.rabbit.support.ListenerExecutionFailedException",
                null)) {
                exceptionClass = ClassUtils
                    .forName("org.springframework.amqp.rabbit.support.ListenerExecutionFailedException", null);
                try {
                    Constructor<?> constructor = exceptionClass.getConstructor(String.class, Throwable.class, Message.class);
                    e = (Exception)BeanUtils.instantiateClass(constructor, compatibleException.getMessage(),
                            compatibleException.getCause(), compatibleException.getFailedMessage());
                } catch (NoSuchMethodException ex) {
                    Constructor<?> constructor = exceptionClass.getConstructor(String.class, Throwable.class, Message[].class);
                    e = (Exception)BeanUtils.instantiateClass(constructor, compatibleException.getMessage(),
                            compatibleException.getCause(), new Message[]{compatibleException.getFailedMessage()});
                }
            }
            if (this.errorHandler != null) {
                try {
                    Object errorResult = ReflectionUtils.invokeMethod(
                        errorHandler.getClass().getMethod("handleError", Message.class,
                            org.springframework.messaging.Message.class, exceptionClass),
                        this.errorHandler, amqpMessage, message, e);
                    // Object errorResult = this.errorHandler.handleError(amqpMessage, message, e);
                    if (errorResult != null) {
                        handleResult(new InvocationResult(errorResult, null, null), amqpMessage, channel, message);
                    } else {
                        logger.trace("Error handler returned no result");
                    }
                } catch (Exception ex) {
                    returnOrThrow(amqpMessage, channel, message, ex, ex);
                }
            } else {
                returnOrThrow(amqpMessage, channel, message, e.getCause(), e);
            }
        }
    }

    @Override
    protected org.springframework.messaging.Message<?> toMessagingMessage(Message amqpMessage) {
        org.springframework.messaging.Message<?> message =
            (org.springframework.messaging.Message<?>)messagingMessageConverterAdapter.fromMessage(amqpMessage);
        if (message.getClass() != ErrorMessage.class) {
            Object payload = parsePayload(message);
            if (payload != null) {
                message = new GenericMessage<>(payload, message.getHeaders());
            }
        }
        return message;
    }

    @Override
    protected Message buildMessage(Channel channel, Object result, Type genericType) {
        org.springframework.amqp.support.converter.MessageConverter converter = getMessageConverter();
        if (converter != null && !(result instanceof org.springframework.amqp.core.Message)) {
            if (result instanceof org.springframework.messaging.Message) {
                Object payload = ((org.springframework.messaging.Message<?>)result).getPayload();
                if (!(payload instanceof String) && !(payload instanceof byte[])) {
                    result = messageConverter.toMessage(payload,
                        ((org.springframework.messaging.Message<?>)result).getHeaders());
                }
                return getMessagingMessageConverter().toMessage(result, new MessageProperties());
            } else if (result instanceof io.github.hyfsy.frame.message.Message) {
                Object payload = ((io.github.hyfsy.frame.message.Message)result).getPayload();
                if (!(payload instanceof String) && !(payload instanceof byte[])) {
                    result = messageConverter.toMessage(payload,
                        new MessageHeaders(((io.github.hyfsy.frame.message.Message)result).getHeaders()));
                }
                Message message = getMessagingMessageConverter().toMessage(result, new MessageProperties());
                message.getMessageProperties().setContentType(MessageProperties.CONTENT_TYPE_JSON);
                message.getMessageProperties().getHeaders().put(AbstractJavaTypeMapper.DEFAULT_CLASSID_FIELD_NAME,
                    genericType.getTypeName());
                return message;
            } else {
                if (!(result instanceof String) && !(result instanceof byte[])) {
                    result = messageConverter.toMessage(result, null).getPayload();
                }
                Message message = converter.toMessage(result, new MessageProperties(), genericType);
                message.getMessageProperties().setContentType(MessageProperties.CONTENT_TYPE_JSON);
                message.getMessageProperties().getHeaders().put(AbstractJavaTypeMapper.DEFAULT_CLASSID_FIELD_NAME,
                    genericType.getTypeName());
                return message;
            }
        } else {
            if (!(result instanceof org.springframework.amqp.core.Message)) {
                throw new MessageConversionException(
                    "No MessageConverter specified - cannot handle message [" + result + "]");
            }
            return (org.springframework.amqp.core.Message)result;
        }
    }

    private Object parsePayload(org.springframework.messaging.Message<?> message) {
        Object payload = null;
        if (listener instanceof ListenerInfoAware) {
            ListenerInfoAware listenerInfoAware = (ListenerInfoAware)listener;
            Type messageType = listenerInfoAware.getMessageType();
            Type rawType = messageType;
            if (messageType instanceof ParameterizedType) {
                rawType = ((ParameterizedType)messageType).getRawType();
            }
            if (Objects.equals(rawType, org.springframework.messaging.Message.class)
                || Objects.equals(rawType, io.github.hyfsy.frame.message.Message.class)) {
                if (messageType instanceof ParameterizedType) {
                    messageType = ((ParameterizedType) messageType).getActualTypeArguments()[0];
                }
            }
            if (!Objects.equals(messageType, Message.class)) {
                if (Objects.equals(messageType, message.getPayload().getClass())) {
                    payload = message.getPayload();
                } else if (Objects.equals(messageType, String.class)) {
                    if (message.getPayload() instanceof byte[]) {
                        payload = new String((byte[])message.getPayload(), StandardCharsets.UTF_8);
                    }
                    else {
                        payload = String.valueOf(message.getPayload());
                    }
                } else if (messageType == io.github.hyfsy.frame.message.Message.class) {
                    payload = ((SmartMessageConverter)messageConverter).fromMessage(message,
                        message.getPayload().getClass(), listenerInfoAware.getConversionHint());
                }
                // if the messageType has not Generic Parameter
                else if (messageType instanceof Class) {
                    payload = messageConverter.fromMessage(message, (Class<?>)messageType);
                } else {
                    // if the messageType has Generic Parameter, then use SmartMessageConverter#fromMessage with
                    // third parameter "conversionHint".
                    // we have validate the MessageConverter is SmartMessageConverter in this#getMethodParameter.
                    if (messageConverter instanceof SmartMessageConverter) {
                        payload = ((SmartMessageConverter)messageConverter).fromMessage(message,
                            (Class<?>)((ParameterizedType)messageType).getRawType(),
                            listenerInfoAware.getConversionHint());
                    }
                }
            }
        }
        return payload;
    }

    private Object argumentResolve(Message amqpMessage, org.springframework.messaging.Message<?> message) {
        Object args = null;
        if (listener instanceof ListenerInfoAware) {
            ListenerInfoAware listenerInfoAware = (ListenerInfoAware)listener;
            Type messageType = listenerInfoAware.getMessageType();
            if (messageType instanceof ParameterizedType) {
                messageType = ((ParameterizedType)messageType).getRawType();
            }
            if (Objects.equals(messageType, byte[].class)) {
                return amqpMessage.getBody();
            } else if (Objects.equals(messageType, String.class)) {
                return new String(amqpMessage.getBody(), StandardCharsets.UTF_8);
            } else if (Objects.equals(messageType, Message.class)) {
                return amqpMessage;
            } else {
                if (Objects.equals(messageType, org.springframework.messaging.Message.class)) {
                    return message;
                } else if (Objects.equals(messageType, io.github.hyfsy.frame.message.Message.class)) {
                    MessageBuilder builder = new MessageBuilder().setPayload(message.getPayload());
                    builder.setTopic((String)message.getHeaders().get(AmqpHeaders.RECEIVED_EXCHANGE));
                    builder.setType((String)message.getHeaders().get(AmqpHeaders.RECEIVED_ROUTING_KEY));
                    builder.putHeaders(message.getHeaders());
                    builder.removeHeader(MessageBuilder.TOPIC).removeHeader(MessageBuilder.TYPE);
                    return builder.build();
                }
                // payload
                else {
                    return message.getPayload();
                }
            }

        } else {
            args = message;
        }
        return args;
    }

    private InvocationResult invokeHandler(Message amqpMessage, Channel channel,
        org.springframework.messaging.Message<?> message, Object arg) {
        try {
            if (listener instanceof MQMessageListener) {
                ((MQMessageListener)listener).onMessage(arg);
                return new InvocationResult(null, null, void.class);
            } else if (listener instanceof MQReplyMessageListener) {
                Object returnMessage = ((MQReplyMessageListener)listener).onMessage(arg);
                return new InvocationResult(returnMessage, null, returnMessage.getClass());
            } else {
                throw new IllegalStateException("bean not a MQMessageListener or MQReplyMessageListener");
            }
        } catch (MessagingException ex) {
            throw new ListenerExecutionFailedException(
                "Listener method could not be invoked with the incoming message: " + message.getPayload(), ex,
                amqpMessage);
        } catch (Exception ex) {
            throw new ListenerExecutionFailedException("Listener threw exception", ex, amqpMessage);
        }
    }

    private void returnOrThrow(Message amqpMessage, Channel channel, org.springframework.messaging.Message<?> message,
        Throwable throwableToReturn, Exception exceptionToThrow) throws Exception { // NOSONAR
        if (!this.returnExceptions) {
            throw exceptionToThrow;
        }
        try {
            handleResult(new InvocationResult(new RemoteInvocationResult(throwableToReturn), null, null), amqpMessage,
                channel, message);
        } catch (ReplyFailureException rfe) {
            if (listener instanceof MQMessageListener) {
                throw exceptionToThrow;
            } else {
                throw rfe;
            }
        }
    }

    private class MessagingMessageConverterAdapter extends MessagingMessageConverter {

        private final Object bean;

        private final Type inferredArgumentType;

        public MessagingMessageConverterAdapter(Object bean) {
            this.bean = bean;
            this.inferredArgumentType = determineInferredType();
        }

        @Override
        protected Object extractPayload(Message message) {
            MessageProperties messageProperties = message.getMessageProperties();
            if (this.bean != null) {
                messageProperties.setTargetBean(this.bean);
            }
            if (this.inferredArgumentType != null) {
                messageProperties.setInferredArgumentType(this.inferredArgumentType);
            }
            return extractMessage(message);
        }

        private Type determineInferredType() {
            if (bean instanceof ListenerInfoAware) {
                ListenerInfoAware listenerInfoAware = (ListenerInfoAware)bean;
                return listenerInfoAware.getMessageType();
            }
            return null;
        }
    }
}