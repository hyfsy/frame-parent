
package io.github.hyfsy.frame.message.listener;

public interface MQMessageListener<T> {

    void onMessage(T message);

}
