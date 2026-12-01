
package io.github.hyfsy.frame.message.config;

import io.github.hyfsy.frame.message.listener.*;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.core.BridgeMethodResolver;
import org.springframework.core.MethodParameter;
import org.springframework.core.ResolvableType;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.*;

/**
 * 方法通过返回值参数来适配两种不同的监听器的注册逻辑
 */
public class MQMessageListenerMethodAdapter {

    private final String beanName;
    private final Method method;
    private final ApplicationContext context;

    private final MessageListener ann;
    private final ResolvableType messageType;
    private final ResolvableType returnType;

    public MQMessageListenerMethodAdapter(String beanName, Class<?> targetClass, Method method,
        ApplicationContext context) {
        this.beanName = beanName;
        this.method = BridgeMethodResolver.findBridgedMethod(method);
        this.context = context;
        Method targetMethod =
            (!Proxy.isProxyClass(targetClass) ? AopUtils.getMostSpecificMethod(method, targetClass) : this.method);
        this.ann = AnnotatedElementUtils.findMergedAnnotation(targetMethod, MessageListener.class);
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
        if (returnType.equals(ResolvableType.forType(void.class))) {
            listenerRegistry.register(beanName, new MethodListener<>(), ann, method);
        }
        // reply message
        else {
            listenerRegistry.register(beanName, new ReplyMethodListener<>(), ann, method);
        }
    }

    /**
     * Invoke the event listener method with the given argument values.
     */
    @Nullable
    protected Object doInvoke(Object... args) {
        Object bean = getTargetBean();
        ReflectionUtils.makeAccessible(this.method);
        try {
            return this.method.invoke(bean, args);
        } catch (IllegalArgumentException ex) {
            assertTargetBean(this.method, bean, args);
            throw new IllegalStateException(getInvocationErrorMessage(bean, ex.getMessage(), args), ex);
        } catch (IllegalAccessException ex) {
            throw new IllegalStateException(getInvocationErrorMessage(bean, ex.getMessage(), args), ex);
        } catch (InvocationTargetException ex) {
            // Throw underlying exception
            Throwable targetException = ex.getTargetException();
            if (targetException instanceof RuntimeException) {
                throw (RuntimeException)targetException;
            } else {
                String msg = getInvocationErrorMessage(bean, "Failed to invoke event listener method", args);
                throw new UndeclaredThrowableException(targetException, msg);
            }
        }
    }

    protected Object getTargetBean() {
        Assert.notNull(this.context, "context must no be null");
        return this.context.getBean(this.beanName);
    }

    private String getInvocationErrorMessage(Object bean, String message, Object[] resolvedArgs) {
        StringBuilder sb = new StringBuilder(getDetailedErrorMessage(bean, message));
        sb.append("Resolved arguments: \n");
        for (int i = 0; i < resolvedArgs.length; i++) {
            sb.append("[").append(i).append("] ");
            if (resolvedArgs[i] == null) {
                sb.append("[null] \n");
            } else {
                sb.append("[type=").append(resolvedArgs[i].getClass().getName()).append("] ");
                sb.append("[value=").append(resolvedArgs[i]).append("]\n");
            }
        }
        return sb.toString();
    }

    protected String getDetailedErrorMessage(Object bean, String message) {
        StringBuilder sb = new StringBuilder(message).append("\n");
        sb.append("HandlerMethod details: \n");
        sb.append("Bean [").append(bean.getClass().getName()).append("]\n");
        sb.append("Method [").append(this.method.toGenericString()).append("]\n");
        return sb.toString();
    }

    private void assertTargetBean(Method method, Object targetBean, Object[] args) {
        Class<?> methodDeclaringClass = method.getDeclaringClass();
        Class<?> targetBeanClass = targetBean.getClass();
        if (!methodDeclaringClass.isAssignableFrom(targetBeanClass)) {
            String msg = "The event listener method class '" + methodDeclaringClass.getName()
                + "' is not an instance of the actual bean class '" + targetBeanClass.getName()
                + "'. If the bean requires proxying "
                + "(e.g. due to @Transactional), please use class-based proxying.";
            throw new IllegalStateException(getInvocationErrorMessage(targetBean, msg, args));
        }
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
