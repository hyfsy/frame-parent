
package io.github.hyfsy.frame.message.listener;

import java.lang.reflect.AnnotatedElement;

public interface MQListenerRegistry {

    <T> void register(String beanName, MQMessageListener<T> listener, MessageListener ann,
        AnnotatedElement annotatedElement);

    <T, R> void register(String beanName, MQReplyMessageListener<T, R> listener, MessageListener ann,
        AnnotatedElement annotatedElement);

}
