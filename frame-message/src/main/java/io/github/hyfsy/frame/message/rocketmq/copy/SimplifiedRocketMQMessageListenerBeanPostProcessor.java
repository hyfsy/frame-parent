
package io.github.hyfsy.frame.message.rocketmq.copy;

import io.github.hyfsy.frame.message.rocketmq.RocketMQReplyListenerAdapter;
import io.github.hyfsy.frame.message.listener.MQListenerRegistry;
import io.github.hyfsy.frame.message.listener.*;
import io.github.hyfsy.frame.message.rocketmq.RocketMQListenerAdapter;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListenerBeanPostProcessor;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.apache.rocketmq.spring.core.RocketMQReplyListener;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.OrderComparator;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.core.env.Environment;
import org.springframework.util.StringUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Method;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 1.额外支持简化rocketmq的原注解，变更为 {@link MessageListener}
 * <p>
 * 2.改用自己的 {@link ListenerContainerConfiguration}
 */
public class SimplifiedRocketMQMessageListenerBeanPostProcessor
    implements ApplicationContextAware, BeanPostProcessor, InitializingBean, MQListenerRegistry {

    private ApplicationContext applicationContext;

    private RocketMQMessageListenerBeanPostProcessor.AnnotationEnhancer enhancer;

    // 改了这里
    private ListenerContainerConfiguration listenerContainerConfiguration;

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        return bean;
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        Class<?> targetClass = AopUtils.getTargetClass(bean);

        RocketMQMessageListener ann = targetClass.getAnnotation(RocketMQMessageListener.class);
        if (ann != null) {
            RocketMQMessageListener enhance = this.enhance(targetClass, ann);
            if (getListenerContainerConfiguration() != null) {
                this.listenerContainerConfiguration.registerContainer(beanName, bean, enhance);
            }
        }

        return bean;
    }

    // 改了这里，添加防止BeanPostProcessor过早创建该对象导致的日志输出
    private ListenerContainerConfiguration getListenerContainerConfiguration() {
        if (this.listenerContainerConfiguration == null) {
            this.listenerContainerConfiguration = this.applicationContext.getBean(ListenerContainerConfiguration.class);
        }
        return this.listenerContainerConfiguration;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        buildEnhancer();
        // this.listenerContainerConfiguration = this.applicationContext.getBean(ListenerContainerConfiguration.class);
    }

    private void buildEnhancer() {
        if (this.applicationContext != null) {
            Map<String, RocketMQMessageListenerBeanPostProcessor.AnnotationEnhancer> enhancersMap =
                this.applicationContext
                    .getBeansOfType(RocketMQMessageListenerBeanPostProcessor.AnnotationEnhancer.class, false, false);
            if (enhancersMap.size() > 0) {
                List<RocketMQMessageListenerBeanPostProcessor.AnnotationEnhancer> enhancers =
                    enhancersMap.values().stream().sorted(new OrderComparator()).collect(Collectors.toList());
                this.enhancer = (attrs, element) -> {
                    Map<String, Object> newAttrs = attrs;
                    for (RocketMQMessageListenerBeanPostProcessor.AnnotationEnhancer enh : enhancers) {
                        newAttrs = enh.apply(newAttrs, element);
                    }
                    return attrs;
                };
            }
        }
    }

    private RocketMQMessageListener enhance(AnnotatedElement element, RocketMQMessageListener ann) {
        return this.enhancer == null ? ann
            : AnnotationUtils.synthesizeAnnotation(
                this.enhancer.apply(AnnotationUtils.getAnnotationAttributes(ann), element),
                RocketMQMessageListener.class, null);
    }

    // ============================= 自己的扩展 ====================================================

    @Override
    public <T> void register(String beanName, MQMessageListener<T> listener, MessageListener ann,
        AnnotatedElement annotatedElement) {
        doRegister(beanName, listener, ann, annotatedElement);
    }

    @Override
    public <T, R> void register(String beanName, MQReplyMessageListener<T, R> listener, MessageListener ann,
        AnnotatedElement annotatedElement) {
        doRegister(beanName, listener, ann, annotatedElement);
    }

    private void doRegister(String beanName, Object bean, MessageListener ann, AnnotatedElement annotatedElement) {
        if (listenerContainerConfiguration != null) {
            RocketMQMessageListener enhance = enhanceAndConvert(bean, ann, annotatedElement);
            if (bean instanceof RocketMQListener || bean instanceof RocketMQReplyListener) {
                listenerContainerConfiguration.registerContainer(beanName, bean, enhance);
            } else if (bean instanceof MQMessageListener) {
                RocketMQListenerAdapter<?> listener = new RocketMQListenerAdapter<>((MQMessageListener<?>)bean);
                listenerContainerConfiguration.registerContainer(beanName, listener, enhance);
            } else if (bean instanceof MQReplyMessageListener) {
                RocketMQReplyListenerAdapter<?, ?> listener =
                    new RocketMQReplyListenerAdapter<>((MQReplyMessageListener<?, ?>)bean);
                listenerContainerConfiguration.registerContainer(beanName, listener, enhance);
            } else {
                listenerContainerConfiguration.registerContainer(beanName, bean, enhance);
            }
        }
    }

    private RocketMQMessageListener enhanceAndConvert(Object bean, MessageListener ann, AnnotatedElement element) {
        Map<String, Object> attributes = getAnnotationAttributes(bean, ann, element);
        if (this.enhancer != null) {
            attributes = enhancer.apply(attributes, element);
        }
        return AnnotationUtils.synthesizeAnnotation(attributes, RocketMQMessageListener.class, null);
    }

    private Map<String, Object> getAnnotationAttributes(Object bean, MessageListener ann, AnnotatedElement element) {
        Environment environment = applicationContext.getEnvironment();

        Map<String, Object> attributes = new HashMap<>();

        // custom
        String topic = ann.topic();
        if (StringUtils.hasText(topic)) {
            topic = environment.resolvePlaceholders(topic);
        } else {
            topic = environment.getProperty("spring.application.name");
        }
        attributes.put("topic", topic);
        attributes.put("selectorExpression", environment.resolvePlaceholders(ann.type()));
        // 默认tag，broker指定服务端过滤才会被修改为sql92
        attributes.put("selectorType", org.apache.rocketmq.spring.annotation.SelectorType.TAG);
        // 暂时注释掉，等有需求再启用，开启需同步修改 {@link MessageListener#selectorType}
        // attributes.put("selectorType",
        // org.apache.rocketmq.spring.annotation.SelectorType.valueOf(ann.selectorType().name()));
        attributes.put("consumeMode",
            org.apache.rocketmq.spring.annotation.ConsumeMode.valueOf(ann.consumeMode().name()));
        attributes.put("messageModel",
            org.apache.rocketmq.spring.annotation.MessageModel.valueOf(ann.messageModel().name()));

        // default
        attributes.put("consumerGroup", getConsumerGroup(bean, ann, element));
        attributes.put("consumeThreadMax", 64);
        attributes.put("consumeThreadNumber", 20);
        attributes.put("maxReconsumeTimes", -1);
        attributes.put("consumeTimeout", 15L);
        attributes.put("replyTimeout", 3000);
        attributes.put("accessKey", "${rocketmq.consumer.access-key:}");
        attributes.put("secretKey", "${rocketmq.consumer.secret-key:}");
        attributes.put("enableMsgTrace", false);
        attributes.put("customizedTraceTopic", "${rocketmq.consumer.customized-trace-topic:}");
        attributes.put("nameServer", "${rocketmq.name-server:}");
        attributes.put("accessChannel", "${rocketmq.access-channel:}");
        attributes.put("tlsEnable", "false");
        attributes.put("namespace", "");
        attributes.put("delayLevelWhenNextConsume", 0);
        attributes.put("suspendCurrentQueueTimeMillis", 1000);
        attributes.put("awaitTerminationMillisWhenShutdown", 1000);
        attributes.put("instanceName", "DEFAULT");

        return attributes;
    }

    /**
     * 结构：appName%class%method
     *
     * @param bean 监听器执行对象
     * @param ann 注解
     * @param element 注解注释的元素
     * @return 组名
     */
    private String getConsumerGroup(Object bean, MessageListener ann, AnnotatedElement element) {
        Environment environment = applicationContext.getEnvironment();

        String separator = "%";

        String appName = environment.getProperty("spring.application.name", "");

        // 注解放method上才需要用tags来区分不同的consumer
        // 如果一个类里配了多个listener，并且方法名相同且都配置了SQL92，则默认放在同一个组里，这是个逻辑bug，培训通知下不要这么搞就行
        // 目前没想到其他更好的方法，就这样吧 FIXME
        String labels = environment.resolvePlaceholders(ann.type());
        labels = ""; // 统一点，就类名+方法名
        // if (ann.selectorType() == SelectorType.SQL92) {
        // labels = ""; // 太长了忽略
        // }
        String identity;
        if (element instanceof Class) {
            identity = ((Class<?>)element).getName();
            labels = "";
        } else if (element instanceof Method) {
            Method method = ((Method)element);
            identity = method.getDeclaringClass().getName() + separator + method.getName();
        } else {
            throw new UnsupportedOperationException(
                "Unknown annotatedElement: " + element.getClass().getName() + ", bean: " + bean.getClass().getName());
        }
        String group = appName + separator + identity + ("".equals(labels) ? "" : separator + labels);
        // 适配rocketmq规范
        // 注意broker会根据组名创建物理文件，所以 | 规范上支持，但向broker发送数据会报错（ConsumeQueue文件创建失败）
        group = group.replaceAll("[^%|a-zA-Z0-9_-]", "_");
        return group;
    }
}
