
package io.github.hyfsy.frame.message.transaction;

/**
 * 消息事务处理器注册，维护所有的消息事务处理器，推荐在系统可用前就维护好所有的处理器
 */
public interface MessageTransactionProcessorRegistry {

    /**
     * 获取消息事务处理器
     * 
     * @param transactionName 事务名称
     * @return 消息事务处理器
     * @throws IllegalStateException 消息事务处理器不存在
     */
    MessageTransactionProcessor<?> getMessageTransactionProcessor(String transactionName);

    /**
     * 判断事务名称对应的消息事务处理器是否存在
     * 
     * @param transactionName 事务名称
     * @return 消息事务处理器存在返回true，否则返回false
     */
    boolean containsMessageTransactionProcessor(String transactionName);

    /**
     * 注册消息事务处理器
     *
     * @param transactionName 事务名称
     * @param processor 消息事务处理器
     */
    void registerMessageTransactionProcessor(String transactionName, MessageTransactionProcessor<?> processor);

}
