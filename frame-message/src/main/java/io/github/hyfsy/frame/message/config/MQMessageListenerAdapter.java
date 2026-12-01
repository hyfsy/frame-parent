
package io.github.hyfsy.frame.message.config;

import java.lang.reflect.Method;
import java.lang.reflect.Type;

import org.springframework.core.BridgeMethodResolver;
import org.springframework.core.MethodParameter;
import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.lang.Nullable;

import io.github.hyfsy.frame.message.listener.*;

/**
 * 方法通过listener实例来适配两种不同的监听器的注册逻辑
 */
public class MQMessageListenerAdapter {

    private final String beanName;
    private final Object listener;
    private final Method method;
    private final ResolvableType messageType;
    private final ResolvableType returnType;

    public MQMessageListenerAdapter(String beanName, Object listener) {
        this.beanName = beanName;
        this.listener = listener;
        Method method = null;
        for (Method m : listener.getClass().getMethods()) {
            if (m.getName().equals("onMessage") && !m.isBridge()) {
                method = m;
                break;
            }
        }
        if (method == null) {
            throw new IllegalStateException("Can't find onMessage on listener: " + listener.getClass());
        }
        this.method = BridgeMethodResolver.findBridgedMethod(method);

        this.messageType = resolveDeclaredMessageType(method);
        this.returnType = ResolvableType.forClass(method.getReturnType());
    }

    private ResolvableType resolveDeclaredMessageType(Method method) {
        int count = method.getParameterCount();
        if (count > 1) {
            throw new IllegalStateException("Maximum one parameter is allowed for message listener method: " + method);
        }

        if (count == 0) {
            throw new IllegalStateException("Message parameter is mandatory for message listener method: " + method);
        }

        return ResolvableType.forMethodParameter(method, 0);
    }

    public void init(MQListenerRegistry listenerRegistry) {
        MessageListener ann = AnnotatedElementUtils.findMergedAnnotation(listener.getClass(), MessageListener.class);
        if (returnType.equals(ResolvableType.forType(void.class))) {
            listenerRegistry.register(beanName, new MethodListener<>(), ann, listener.getClass());
        }
        // reply message
        else {
            listenerRegistry.register(beanName, new ReplyMethodListener<>(), ann, listener.getClass());
        }
    }

    /**
     * Invoke the event listener method with the given argument values.
     */
    @Nullable
    protected Object doInvoke(Object... args) {
        if (listener instanceof MQMessageListener) {
            ((MQMessageListener)listener).onMessage(args[0]);
            return null;
        } else if (listener instanceof MQReplyMessageListener) {
            return ((MQReplyMessageListener)listener).onMessage(args[0]);
        }
        throw new UnsupportedOperationException("listener not support");
    }

    private class MethodListener<T> implements MQMessageListener<T>, ListenerInfoAware {

        @Override
        public void onMessage(T message) {
            doInvoke(message);
        }

        @Override
        public Type getMessageType() {
            return messageType.getType();
        }

        @Override
        public Object getConversionHint() {
            return new MethodParameter(method, 0);
        }
    }

    private class ReplyMethodListener<T, R> implements MQReplyMessageListener<T, R>, ListenerInfoAware {

        @SuppressWarnings("unchecked")
        @Override
        public R onMessage(T message) {
            return (R)doInvoke(message);
        }

        @Override
        public Type getMessageType() {
            return messageType.getType();
        }

        @Override
        public Object getConversionHint() {
            return new MethodParameter(method, 0);
        }
    }
}
