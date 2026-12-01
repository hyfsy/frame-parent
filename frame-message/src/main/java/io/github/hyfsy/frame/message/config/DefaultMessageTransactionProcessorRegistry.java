
package io.github.hyfsy.frame.message.config;

import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessor;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import io.github.hyfsy.frame.message.transaction.phasecommit.PhaseCommitMessageTransactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.framework.autoproxy.AutoProxyUtils;
import org.springframework.aop.scope.ScopedObject;
import org.springframework.aop.scope.ScopedProxyUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanFactoryAware;
import org.springframework.beans.factory.BeanInitializationException;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.core.MethodIntrospector;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.ClassUtils;
import org.springframework.util.CollectionUtils;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DefaultMessageTransactionProcessorRegistry
    implements SmartInitializingSingleton, BeanFactoryAware, MessageTransactionProcessorRegistry {

    private static final Logger LOG = LoggerFactory.getLogger(DefaultMessageTransactionProcessorRegistry.class);

    private final Map<String, MessageTransactionProcessor<?>> processorMap = new ConcurrentHashMap<>();

    private ConfigurableListableBeanFactory beanFactory;

    @Override
    public void afterSingletonsInstantiated() {
        Assert.state(this.beanFactory != null, "No ConfigurableListableBeanFactory set");
        String[] beanNames = beanFactory.getBeanNamesForType(Object.class);
        for (String beanName : beanNames) {
            if (!ScopedProxyUtils.isScopedTarget(beanName)) {
                Class<?> type = null;
                try {
                    type = AutoProxyUtils.determineTargetClass(beanFactory, beanName);
                } catch (Throwable ex) {
                    // An unresolvable bean type, probably from a lazy bean - let's ignore it.
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("Could not resolve target class for bean with name '" + beanName + "'", ex);
                    }
                }
                if (type != null) {
                    if (ScopedObject.class.isAssignableFrom(type)) {
                        try {
                            Class<?> targetClass = AutoProxyUtils.determineTargetClass(beanFactory,
                                ScopedProxyUtils.getTargetBeanName(beanName));
                            if (targetClass != null) {
                                type = targetClass;
                            }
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
                        throw new BeanInitializationException("Failed to process @MessageTransactional "
                            + "annotation on bean with name '" + beanName + "'", ex);
                    }
                }
            }
        }
    }

    private void processBean(final String beanName, final Class<?> targetType) {
        if (!isSpringContainerClass(targetType)) {
            Map<Method, PhaseCommitMessageTransactional> annotatedMethods = null;
            try {
                annotatedMethods = MethodIntrospector.selectMethods(targetType,
                    (MethodIntrospector.MetadataLookup<PhaseCommitMessageTransactional>) method -> AnnotatedElementUtils
                        .findMergedAnnotation(method, PhaseCommitMessageTransactional.class));
            } catch (Throwable ex) {
                // An unresolvable type in a method signature, probably from a lazy bean - let's ignore it.
                if (LOG.isDebugEnabled()) {
                    LOG.debug("Could not resolve methods for bean with name '" + beanName + "'", ex);
                }
            }
            // Non-empty set of methods
            if (!CollectionUtils.isEmpty(annotatedMethods)) {
                for (Map.Entry<Method, PhaseCommitMessageTransactional> entry : annotatedMethods.entrySet()) {
                    PhaseCommitMessageTransactional phaseCommitMessageTransactional = entry.getValue();
                    Class<? extends MessageTransactionProcessor<?>> processorClass = phaseCommitMessageTransactional.processor();
                    MessageTransactionProcessor<?> processor =
                        beanFactory.getBeanProvider(processorClass).getIfAvailable();
                    if (processor == null) {
                        processor = BeanUtils.instantiateClass(processorClass);
                    }
                    Method method = entry.getKey();
                    registerMessageTransactionProcessor(method.toString(), processor);
                }
                if (LOG.isDebugEnabled()) {
                    LOG.debug(annotatedMethods.size() + " @EventListener methods processed on bean '" + beanName + "': "
                        + annotatedMethods);
                }
            }
        }
    }

    private static boolean isSpringContainerClass(Class<?> clazz) {
        return (clazz.getName().startsWith("org.springframework.")
            && !AnnotatedElementUtils.isAnnotated(ClassUtils.getUserClass(clazz), Component.class));
    }

    @Override
    public void setBeanFactory(BeanFactory beanFactory) throws BeansException {
        if (!(beanFactory instanceof ConfigurableListableBeanFactory)) {
            throw new IllegalStateException("beanFactory not a ConfigurableListableBeanFactory instance");
        }
        this.beanFactory = (ConfigurableListableBeanFactory)beanFactory;
    }

    @Override
    public MessageTransactionProcessor<?> getMessageTransactionProcessor(String transactionName) {
        MessageTransactionProcessor<?> processor = processorMap.get(transactionName);
        Assert.state(processor != null, "No MessageTransactionProcessor set found in transaction: " + transactionName);
        return processor;
    }

    @Override
    public boolean containsMessageTransactionProcessor(String transactionName) {
        return processorMap.get(transactionName) != null;
    }

    @Override
    public void registerMessageTransactionProcessor(String transactionName, MessageTransactionProcessor<?> processor) {
        processorMap.put(transactionName, processor);
    }

}
