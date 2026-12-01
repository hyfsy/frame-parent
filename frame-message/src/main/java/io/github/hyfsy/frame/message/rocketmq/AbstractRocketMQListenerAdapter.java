
package io.github.hyfsy.frame.message.rocketmq;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import org.springframework.aop.framework.AopProxyUtils;

import io.github.hyfsy.frame.message.listener.ListenerInfoAware;
import io.github.hyfsy.frame.message.listener.MQMessageListener;
import io.github.hyfsy.frame.message.listener.MQReplyMessageListener;

public abstract class AbstractRocketMQListenerAdapter<L> implements ListenerInfoAware {

    protected static final List<Class<?>> SUPPORT_CLASSES =
        Arrays.asList(MQMessageListener.class, MQReplyMessageListener.class);

    protected final L listener;

    public AbstractRocketMQListenerAdapter(L listener) {
        this.listener = listener;
    }

    @Override
    public Type getMessageType() {
        if (listener instanceof ListenerInfoAware) {
            return ((ListenerInfoAware)listener).getMessageType();
        }

        Class<?> targetClass = AopProxyUtils.ultimateTargetClass(listener);
        Type matchedGenericInterface = null;
        while (Objects.nonNull(targetClass)) {
            Type[] interfaces = targetClass.getGenericInterfaces();
            if (Objects.nonNull(interfaces)) {
                for (Type type : interfaces) {
                    if (type instanceof ParameterizedType
                        && (SUPPORT_CLASSES.contains(((ParameterizedType)type).getRawType()))) {
                        matchedGenericInterface = type;
                        break;
                    }
                }
            }
            targetClass = targetClass.getSuperclass();
        }
        if (Objects.isNull(matchedGenericInterface)) {
            return Object.class;
        }

        Type[] actualTypeArguments = ((ParameterizedType)matchedGenericInterface).getActualTypeArguments();
        if (Objects.nonNull(actualTypeArguments) && actualTypeArguments.length > 0) {
            return actualTypeArguments[0];
        }
        return Object.class;
    }

    @Override
    public Object getConversionHint() {
        if (listener instanceof ListenerInfoAware) {
            return ((ListenerInfoAware)listener).getConversionHint();
        }
        return null;
    }
}
