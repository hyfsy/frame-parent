
package io.github.hyfsy.frame.message.listener;

import java.lang.annotation.*;

/**
 * 消息监听，简化rocketmq注解，有特殊需求还是可以走rocketmq的
 */
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Inherited
@Documented
public @interface MessageListener {

    /**
     * 消息主题
     * 
     * @return 消息主题
     */
    String topic() default "";

    /**
     * 仅支持tag模式，sql92使用原生
     * <p>
     * 消息类型，{@link #selectorType()} 为 SQL92 时，表示sql语句
     * 
     * @return 消息类型
     */
    String type();

    /*
     * 暂时注释掉，等有需求再启用
     * 开启需同步修改：
     * 1. {@link SimplifiedRocketMQMessageListenerBeanPostProcessor#getAnnotationAttributes}
     * 2. {@link SimplifiedRocketMQMessageListenerBeanPostProcessor#getConsumerGroup}
     */
    // SelectorType selectorType() default SelectorType.TAG;

    /*
     * 以下属性目前仅RocketMQ使用
     */

    ConsumeMode consumeMode() default ConsumeMode.CONCURRENTLY;

    MessageModel messageModel() default MessageModel.CLUSTERING;

}
