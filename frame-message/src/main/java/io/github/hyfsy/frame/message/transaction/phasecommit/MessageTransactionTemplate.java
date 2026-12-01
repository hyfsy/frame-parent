
package io.github.hyfsy.frame.message.transaction.phasecommit;

import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.Message;
import io.github.hyfsy.frame.message.MessageException;
import io.github.hyfsy.frame.message.transaction.*;
import io.github.hyfsy.frame.message.transaction.phasecommit.checker.MessageTransactionEnvironmentChecker;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.List;

/**
 * 消息事务模板
 */
public class MessageTransactionTemplate implements ApplicationContextAware {

    private final MQClient mqClient;
    private final MessageTransactionProcessorRegistry registry;
    private ApplicationContext context;

    private List<MessageTransactionEnvironmentChecker> checkers = new ArrayList<>();

    public MessageTransactionTemplate(MQClient mqClient, MessageTransactionProcessorRegistry registry) {
        this.mqClient = mqClient;
        this.registry = registry;
    }

    /**
     * 消息事务内执行业务逻辑
     * 
     * @param transactionName 消息事务名称
     * @param invoker 业务逻辑执行器
     * @param processor 消息事务处理器
     * @param args 消息创建用的参数
     * @throws MessageTransactionException 消息事务处理错误
     */
    public Object execute(String transactionName, MessageTransactionOperationInvoker invoker,
                          MessageTransactionProcessor<?> processor, Object[] args) throws MessageTransactionException {

        checkTransactionEnvironment();
        checkTransactionProcessorEnvironment(transactionName, processor);

        try (MessageTransaction transaction = MessageTransaction.begin(transactionName, invoker)) {
            Object payload = processor.createMessagePayload(args);
            mqClient.sendTransaction(processor.type(), payload);
            return transaction.getResult();
        } catch (Throwable t) {
            throw new MessageTransactionException("MessageTransactionTemplate execute failed", t);
        }
    }

    /**
     * 消息事务手动回查
     *
     * @param transactionName 消息事务名称
     * @param message 事务消息对象
     * @return 是否提交事务消息
     * @throws MessageException 消息事务处理错误
     */
    public TransactionResolution check(String transactionName, Message<?> message) throws MessageTransactionException {
        boolean contains = registry.containsMessageTransactionProcessor(transactionName);
        if (!contains) {
            String processorClassString = message.getHeader(MessageTransaction.X_TX_PROCESSOR_CLASS, String.class);
            if (processorClassString == null) {
                throw new MessageTransactionException(
                    "ProcessClass not found in header " + MessageTransaction.X_TX_PROCESSOR_CLASS + ", message: " + message);
            }
            Class<? extends MessageTransactionProcessor<?>> processorClass;
            try {
                processorClass = (Class<? extends MessageTransactionProcessor<?>>)Class.forName(processorClassString);
            } catch (ClassNotFoundException e) {
                throw new MessageTransactionException("Processor class not found: " + processorClassString, e);
            }
            MessageTransactionProcessor<?> processor = context.getBeanProvider(processorClass).getIfAvailable();
            if (processor == null) {
                processor = BeanUtils.instantiateClass(processorClass);
            }
            registry.registerMessageTransactionProcessor(transactionName, processor);
        }

        try {
            return MessageTransaction.check(registry, message);
        } catch (Throwable t) {
            throw new MessageTransactionException("MessageTransactionTemplate check failed", t);
        }
    }

    private void checkTransactionEnvironment() {
        for (MessageTransactionEnvironmentChecker checker : checkers) {
            checker.check();
        }
    }

    private void checkTransactionProcessorEnvironment(String transactionName,
        MessageTransactionProcessor<?> processor) {
        boolean contains = registry.containsMessageTransactionProcessor(transactionName);
        if (!contains) {
            registry.registerMessageTransactionProcessor(transactionName, processor);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    public void setMessageTransactionEnvironmentCheckers(List<MessageTransactionEnvironmentChecker> checkers) {
        Assert.notNull(checkers, "messageTransactionEnvironmentCheckers must not be null");
        this.checkers = checkers;
    }

    public List<MessageTransactionEnvironmentChecker> getMessageTransactionEnvironmentCheckers() {
        return checkers;
    }
}
