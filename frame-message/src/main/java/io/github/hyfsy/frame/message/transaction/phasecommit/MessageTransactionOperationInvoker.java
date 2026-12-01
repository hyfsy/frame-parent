
package io.github.hyfsy.frame.message.transaction.phasecommit;

/**
 * 消息事务业务执行器
 */
public interface MessageTransactionOperationInvoker {

    /**
     * 执行业务逻辑
     * 
     * @return 业务逻辑返回值
     * @throws Throwable 业务执行异常
     */
    Object invoke() throws Throwable;

}
