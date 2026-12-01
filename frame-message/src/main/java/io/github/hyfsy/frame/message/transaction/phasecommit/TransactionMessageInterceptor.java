
package io.github.hyfsy.frame.message.transaction.phasecommit;

import io.github.hyfsy.frame.message.*;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessor;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import org.springframework.aop.framework.AopProxyUtils;

/**
 * 添加一些必要的事务消息头
 */
public class TransactionMessageInterceptor implements MessageInterceptor {

    private final MessageTransactionProcessorRegistry registry;

    public TransactionMessageInterceptor(MessageTransactionProcessorRegistry registry) {
        this.registry = registry;
    }

    @Override
    public void intercept(MessageBuilder builder) {
        MessageTransaction transaction = MessageTransaction.getTransaction(false);
        if (transaction != null) {
            // find processor to get message
            builder.putHeader(MessageTransaction.X_TX_NAME, transaction.getTransactionName());
            // template check support to find processor, also use in checker to check processor exists
            MessageTransactionProcessor<?> processor =
                registry.getMessageTransactionProcessor(transaction.getTransactionName());
            builder.putHeader(MessageTransaction.X_TX_PROCESSOR_CLASS,
                AopProxyUtils.ultimateTargetClass(processor.getClass()).getName());
            // current only for checker convert
            builder.putHeader(MessageConstants.X_MESSAGE_CLASS, builder.getPayload().getClass().getName());
        }
    }
}
