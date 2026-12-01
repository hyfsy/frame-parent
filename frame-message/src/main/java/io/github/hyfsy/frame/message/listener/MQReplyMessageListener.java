
package io.github.hyfsy.frame.message.listener;

public interface MQReplyMessageListener<T, R> {

    R onMessage(T message);

}
