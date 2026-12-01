
package io.github.hyfsy.frame.message.transaction.phasecommit.checker;

import io.github.hyfsy.frame.message.transaction.MessageTransactionException;

/**
 * 检查消息事务是否可启用
 */
public interface MessageTransactionEnvironmentChecker {

    /**
     * 检查操作
     * 
     * @throws MessageTransactionException 消息事务不可启用
     */
    void check() throws MessageTransactionException;

}
