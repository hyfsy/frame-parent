
package io.github.hyfsy.frame.message.transaction.phasecommit;

import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.transaction.phasecommit.checker.MessageTransactionEnvironmentChecker;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessor;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;

public class MessageTransactionalInterceptor implements MethodInterceptor {

    private final MessageTransactionProcessorRegistry registry;

    private final MQClient mqClient;

    private List<MessageTransactionEnvironmentChecker> messageTransactionEnvironmentCheckers = new ArrayList<>();

    public MessageTransactionalInterceptor(MessageTransactionProcessorRegistry registry, MQClient mqClient) {
        this.registry = registry;
        this.mqClient = mqClient;
    }

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        // check message transaction environment
        for (MessageTransactionEnvironmentChecker checker : messageTransactionEnvironmentCheckers) {
            checker.check();
        }

        String transactionName = invocation.getMethod().toString();
        MessageTransactionProcessor<?> processor = registry.getMessageTransactionProcessor(transactionName);
        Object[] arguments = invocation.getArguments();

        try (MessageTransaction transaction = MessageTransaction.begin(transactionName, invocation::proceed)) {
            Object payload = processor.createMessagePayload(arguments);
            mqClient.sendTransaction(processor.type(), payload);
            return transaction.getResult();
        }
    }

    public void setMessageTransactionEnvironmentCheckers(
        List<MessageTransactionEnvironmentChecker> messageTransactionEnvironmentCheckers) {
        Assert.notNull(messageTransactionEnvironmentCheckers, "messageTransactionEnvironmentCheckers must not be null");
        this.messageTransactionEnvironmentCheckers = messageTransactionEnvironmentCheckers;
    }

    public List<MessageTransactionEnvironmentChecker> getMessageTransactionEnvironmentCheckers() {
        return messageTransactionEnvironmentCheckers;
    }
}
