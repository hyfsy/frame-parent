
package io.github.hyfsy.frame.message.config;

import java.lang.reflect.Method;
import java.util.Map;

import io.github.hyfsy.frame.message.listener.MQListenerRegistry;
import io.github.hyfsy.frame.message.listener.MQMessageListener;
import io.github.hyfsy.frame.message.listener.MQReplyMessageListener;
import io.github.hyfsy.frame.message.listener.MessageListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.AopProxyUtils;
import org.springframework.aop.scope.ScopedObject;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

/**
 * 支持listener方法注解的情况
 */
public class MQMessageListenerProcessor implements SmartInitializingSingleton, ApplicationContextAware, Ordered {

    private static final Logger LOG = LoggerFactory.getLogger(MQMessageListenerProcessor.class);

    private final MQListenerRegistry listenerRegistry;

    private ConfigurableApplicationContext context;

    public MQMessageListenerProcessor(MQListenerRegistry listenerRegistry) {
        this.listenerRegistry = listenerRegistry;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) {
        Assert.isTrue(applicationContext instanceof ConfigurableApplicationContext,
            "ApplicationContext does not implement ConfigurableApplicationContext");
        this.context = (ConfigurableApplicationContext)applicationContext;
    }

    @Override
    public void afterSingletonsInstantiated() {

        if (listenerRegistry == null) {
            return;
        }

        String[] beanNames = context.getBeanNamesForType(Object.class);
        for (String beanName : beanNames) {
            if (!ScopedProxyUtils.isScopedTarget(beanName)) {
                Class<?> type = null;
                try {
                    type = AopProxyUtils.ultimateTargetClass(context.getBean(beanName));
                } catch (Throwable ex) {
                    // An unresolvable bean type, probably from a lazy bean - let's ignore it.
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Could not resolve target class for bean with name '" + beanName + "'", ex);
                    }
                }
                if (type != null) {
                    if (ScopedObject.class.isAssignableFrom(type)) {
                        try {
                            type = AopProxyUtils
                                .ultimateTargetClass(context.getBean(ScopedProxyUtils.getTargetBeanName(beanName)));
                        } catch (Throwable ex) {
                            // An invalid scoped proxy arrangement - let's ignore it.
                            if (LOG.isDebugEnabled()) {
                                LOG.debug("Could not resolve target bean for scoped proxy '" + beanName + "'", ex);
                            }
                        }
                    }
                    try {
                        processBean(beanName, type);
                    } catch (Throwable ex) {
                        throw new BeanInitializationException(
                            "Failed to process @MessageListener " + "annotation on bean with name '" + beanName + "'",
                            ex);
                    }
                }
            }
        }
    }

    private void processBean(final String beanName, final Class<?> targetType) {
        processBeanInstance(beanName, targetType);
        processBeanMethod(beanName, targetType);
    }

    private void processBeanInstance(final String beanName, final Class<?> targetType) {
        MessageListener listener = targetType.getAnnotation(MessageListener.class);
        if (listener != null) {
            // Non-empty set of methods
            ConfigurableApplicationContext context = this.context;
            Assert.state(context != null, "No ApplicationContext set");

            Object bean = context.getBean(beanName);

            if (MQMessageListener.class.isAssignableFrom(bean.getClass())
                && MQReplyMessageListener.class.isAssignableFrom(bean.getClass())) {
                throw new IllegalStateException(bean + " cannot be both instance of "
                    + MQMessageListener.class.getName() + " and " + MQReplyMessageListener.class.getName());
            }

            if (!MQMessageListener.class.isAssignableFrom(bean.getClass())
                && !MQReplyMessageListener.class.isAssignableFrom(bean.getClass())) {
                throw new IllegalStateException(bean + " is not instance of " + MQMessageListener.class.getName()
                    + " or " + MQReplyMessageListener.class.getName());
            }

            MQMessageListenerAdapter adapter = new MQMessageListenerAdapter(beanName, context.getBean(beanName));
            adapter.init(listenerRegistry);

            if (LOG.isDebugEnabled()) {
                LOG.debug("@MessageListener class processed on bean '" + beanName + "': " + targetType);
            }
        }
    }

    private void processBeanMethod(final String beanName, final Class<?> targetType) {
        Map<Method, MessageListener> annotatedMethods = null;
        try {
            annotatedMethods = MethodIntrospector.selectMethods(targetType, (MethodIntrospector.MetadataLookup<
                MessageListener>)method -> AnnotatedElementUtils.findMergedAnnotation(method, MessageListener.class));
        } catch (Throwable ex) {
            // An unresolvable type in a method signature, probably from a lazy bean - let's ignore it.
            if (LOG.isDebugEnabled()) {
                LOG.debug("Could not resolve methods for bean with name '" + beanName + "'", ex);
            }
        }
        if (!CollectionUtils.isEmpty(annotatedMethods)) {
            // Non-empty set of methods
            ConfigurableApplicationContext context = this.context;
            Assert.state(context != null, "No ApplicationContext set");
            for (Method method : annotatedMethods.keySet()) {
                Method methodToUse = AopUtils.selectInvocableMethod(method, context.getType(beanName));
                MQMessageListenerMethodAdapter adapter =
                    new MQMessageListenerMethodAdapter(beanName, targetType, methodToUse, context);
                adapter.init(listenerRegistry);
            }
            if (LOG.isDebugEnabled()) {
                LOG.debug(annotatedMethods.size() + " @MessageListener methods processed on bean '" + beanName + "': "
                    + annotatedMethods);
            }
        }
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE - 100; // before RabbitListenerAnnotationBeanPostProcessor
    }
}
