
package io.github.hyfsy.frame.message.transaction;

import io.github.hyfsy.frame.message.Message;

/**
 * 消息事务处理器
 * 
 * @param <T> 消息类型
 */
public interface MessageTransactionProcessor<T> {

    /**
     * 获取事务消息类型
     * 
     * @return 事务消息类型
     */
    String type();

    /**
     * 创建消息体
     * 
     * @param args 创建消息用参数，注解上的processor为注释的方法参数
     * @return 事务消息体
     */
    T createMessagePayload(Object[] args);

    /**
     * 事务回查，通过消息判断是否提交或回滚事务消息
     * 
     * @param message 事务消息
     * @return 是否提交事务消息
     */
    TransactionResolution checkLocalTransaction(Message<T> message);

}
