
package io.github.hyfsy.frame.message.transaction.phasecommit;

import io.github.hyfsy.frame.message.Message;
import io.github.hyfsy.frame.message.transaction.*;
import org.springframework.lang.Nullable;
import org.springframework.util.Assert;

import java.io.Closeable;

/**
 * TODO 抽出接口
 *
 * 消息事务逻辑管理，同一线程只能存在一个消息事务，不支持嵌套消息事务
 */
public class MessageTransaction implements Closeable {

    private static final ThreadLocal<MessageTransaction> MESSAGE_TRANSACTION_THREAD_LOCAL = new ThreadLocal<>();

    /**
     * 事务名称
     */
    public static final String X_TX_NAME = "X_TX_NAME";
    // /**
    //  * 事务消息全类名
    //  * @deprecated {@link io.github.hyfsy.frame.message.MessageConstants#X_MESSAGE_CLASS}
    //  */
    // @Deprecated
    // public static final String X_TX_MESSAGE_CLASS = "X_TX_MESSAGE_CLASS";
    /**
     * 事务消息处理器全类名
     */
    public static final String X_TX_PROCESSOR_CLASS = "X_TX_PROCESSOR_CLASS";

    public static boolean inMessageTransaction() {
        return getTransaction(false) != null;
    }

    /**
     * 获取当前消息事务
     * 
     * @return 消息事务
     * @throws IllegalStateException 事务消息不存在
     */
    public static MessageTransaction getTransaction() {
        return getTransaction(true);
    }

    /**
     * 获取当前消息事务
     *
     * @param required 消息事务是否强制存在
     * @return 消息事务
     * @throws IllegalStateException required为true且事务消息不存在
     */
    public static MessageTransaction getTransaction(boolean required) {
        MessageTransaction transaction = MESSAGE_TRANSACTION_THREAD_LOCAL.get();
        if (required && transaction == null) {
            // 1. not annotated with @MessageTransactional
            // 2. not begun
            // 3. had closed
            // 4. in async invocation
            throw new MessageTransactionException(
                "Message transaction not found, please check whether in message transaction environment");
        }
        return transaction;
    }

    /**
     * 开启消息事务，不支持嵌套开启
     * 
     * @param transactionName 事务名称
     * @param invoker 业务逻辑执行器
     * @return 消息事务
     * @throws IllegalStateException 事务消息已经开启过
     */
    public static MessageTransaction begin(String transactionName, MessageTransactionOperationInvoker invoker) {
        MessageTransaction prevTransaction = MESSAGE_TRANSACTION_THREAD_LOCAL.get();
        if (prevTransaction != null) {
            throw new MessageTransactionException("Message transaction had already begun");
        }
        MessageTransaction transaction = new MessageTransaction(transactionName, invoker);
        MESSAGE_TRANSACTION_THREAD_LOCAL.set(transaction);
        return transaction;
    }

    /**
     * 事务回查，根据返回结果决定是否回滚事务消息，调用方需要根据返回结果进行处理
     * 
     * @return 是否提交事务消息
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static TransactionResolution check(MessageTransactionProcessorRegistry registry, Message message)
        throws Throwable {
        Assert.notNull(registry, "registry must not be null");
        Assert.notNull(message, "message must not be null");
        String transactionName = (String)message.getHeaders().get(X_TX_NAME);
        if (transactionName == null) {
            throw new MessageTransactionException("Not a transaction message");
        }

        MessageTransactionProcessor<?> processor = registry.getMessageTransactionProcessor(transactionName);
        return processor.checkLocalTransaction(message);
    }

    /**
     * 事务名称
     */
    private final String transactionName;
    /**
     * 业务逻辑执行器
     */
    private final MessageTransactionOperationInvoker invoker;
    /**
     * 事务消息对象
     */
    @Nullable
    private Message<?> message;
    /**
     * 业务逻辑是否已执行
     */
    private boolean executed = false;
    /**
     * 业务逻辑结果，业务正常结束为 {@link Object} 或 <code>null</code>，业务异常结束为 {@link ThrowableWrapper}
     */
    @Nullable
    private Object result = null;
    /**
     * 事务消息check状态，用户可通过{@link #setTransactionResolution(TransactionResolution)}在业务逻辑执行阶段调整
     */
    private TransactionResolution transactionResolution = TransactionResolution.COMMIT; // 默认 commit，用户可更改

    public MessageTransaction(String transactionName, MessageTransactionOperationInvoker invoker) {
        this.transactionName = transactionName;
        this.invoker = invoker;
    }

    public String getTransactionName() {
        return transactionName;
    }

    public void setMessage(Message<?> message) {
        this.message = message;
    }

    @Nullable
    public Message<?> getMessage() {
        return message;
    }

    public void setTransactionResolution(TransactionResolution transactionResolution) {
        Assert.notNull(transactionResolution, "transactionResolution must not be null");
        this.transactionResolution = transactionResolution;
    }

    public TransactionResolution getTransactionResolution() {
        return transactionResolution;
    }

    /**
     * 执行用户业务逻辑，非用户使用，结果获取通过 {@link MessageTransaction#getResult()}
     * 
     * @return 是否提交事务消息
     */
    public TransactionResolution executeBusiness() {
        try {
            if (executed) {
                throw new MessageTransactionException("Business has been executed");
            }
            executed = true;
            result = invoker.invoke();
        } catch (Throwable ex) {
            result = new ThrowableWrapper(ex);
            transactionResolution = TransactionResolution.ROLLBACK;
        }
        return transactionResolution;
    }

    /**
     * 获取业务逻辑执行结果，业务逻辑执行失败的异常会直接抛出
     * 
     * @return 业务逻辑执行结果
     * @throws Throwable 业务逻辑执行异常
     */
    @Nullable
    public Object getResult() throws Throwable {
        if (!executed) {
            throw new MessageTransactionException("Business hasn't been executed");
        }
        if (result instanceof ThrowableWrapper) {
            throw ((ThrowableWrapper)result).getOriginal();
        }
        return result;
    }

    /**
     * 业务逻辑是否已执行
     */
    public boolean isExecuted() {
        return executed;
    }

    /**
     * 关闭当前消息事务
     */
    @Override
    public void close() {
        MESSAGE_TRANSACTION_THREAD_LOCAL.remove();
    }

    private static class ThrowableWrapper extends RuntimeException {

        private final Throwable original;

        public ThrowableWrapper(Throwable original) {
            super(original.getMessage(), original);
            this.original = original;
        }

        public Throwable getOriginal() {
            return this.original;
        }
    }

}
