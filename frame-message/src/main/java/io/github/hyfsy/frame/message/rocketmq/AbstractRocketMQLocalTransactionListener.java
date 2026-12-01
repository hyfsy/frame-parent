
package io.github.hyfsy.frame.message.rocketmq;

import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransaction;
import io.github.hyfsy.frame.message.*;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessor;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessorRegistry;
import io.github.hyfsy.frame.message.transaction.TransactionResolution;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.apache.rocketmq.spring.support.RocketMQHeaders;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.messaging.Message;
import org.springframework.messaging.converter.MessageConverter;

/**
 * 方便用户定制化注解参数
 */
public abstract class AbstractRocketMQLocalTransactionListener
    implements RocketMQLocalTransactionListener, ApplicationContextAware {

    private static final Logger LOG = LoggerFactory.getLogger(AbstractRocketMQLocalTransactionListener.class);

    private final MessageTransactionProcessorRegistry registry;
    private final MessageConverterUtil messageConverterUtil;
    private ApplicationContext context;

    public AbstractRocketMQLocalTransactionListener(MessageTransactionProcessorRegistry registry,
        MessageConverter converter) {
        this.registry = registry;
        this.messageConverterUtil = new MessageConverterUtil(converter);
    }

    /**
     * 执行业务逻辑
     *
     * @param msg 消息
     * @param arg 无用
     * @return 是否提交事务消息
     */
    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message msg, Object arg) {

        MessageTransaction transaction = MessageTransaction.getTransaction();
        transaction.setMessage(convertToMessage(msg)); // 缓存事务消息，供用户使用

        TransactionResolution transactionResolution;
        try {
            transactionResolution = transaction.executeBusiness();
        } catch (Throwable e) {
            // 兜底，防意外发生
            LOG.error("executeLocalTransaction failed, msg: {}", msg, e);
            transactionResolution = TransactionResolution.ROLLBACK;
        }
        return convert(transactionResolution);
    }

    /**
     * 事务回查
     *
     * @param msg 消息
     * @return 是否提交事务消息
     */
    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message msg) {

        TransactionResolution transactionResolution;
        try {
            // check processor exist
            if (checkProcessorEnv(msg)) {
                transactionResolution = MessageTransaction.check(registry, convertToMessage(msg));
            } else {
                transactionResolution = TransactionResolution.UNKNOWN;
            }
        } catch (Throwable e) {
            LOG.error("checkLocalTransaction failed, msg: {}", msg, e);
            transactionResolution = TransactionResolution.UNKNOWN; // check阶段尽量不rollback
        }
        return convert(transactionResolution);
    }

    private RocketMQLocalTransactionState convert(TransactionResolution transactionResolution) {
        switch (transactionResolution) {
            case COMMIT:
                return RocketMQLocalTransactionState.COMMIT;
            case ROLLBACK:
                return RocketMQLocalTransactionState.ROLLBACK;
            case UNKNOWN:
                return RocketMQLocalTransactionState.UNKNOWN;
            default:
                throw new IllegalArgumentException("Unknown transactionResolution: " + transactionResolution);
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }

    private boolean checkProcessorEnv(Message<?> msg) {
        String transactionName = msg.getHeaders().get(MessageTransaction.X_TX_NAME, String.class);
        if (transactionName != null) {
            boolean contains = registry.containsMessageTransactionProcessor(transactionName);
            if (!contains) {
                String processorClassString = msg.getHeaders().get(MessageTransaction.X_TX_PROCESSOR_CLASS, String.class);
                if (processorClassString == null) {
                    LOG.error("Processor not found in check phase, message: {}", msg);
                    return false;
                } else {
                    // manual register default instance
                    try {
                        @SuppressWarnings("unchecked")
                        Class<? extends MessageTransactionProcessor<?>> processorClass =
                            (Class<? extends MessageTransactionProcessor<?>>)Class.forName(processorClassString);
                        MessageTransactionProcessor<?> processor =
                            context.getBeanProvider(processorClass).getIfAvailable();
                        if (processor == null) {
                            processor = BeanUtils.instantiateClass(processorClass);
                        }
                        registry.registerMessageTransactionProcessor(transactionName, processor);
                    } catch (ClassNotFoundException e) {
                        LOG.error("Processor class not found in check phase, message: {}", processorClassString);
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private io.github.hyfsy.frame.message.Message<?> convertToMessage(Message<?> message) {
        Object payload = messageConverterUtil.convertPayload(message);
        MessageBuilder builder = new MessageBuilder().setPayload(payload);
        builder.setTopic(message.getHeaders().get(RocketMQHeaders.PREFIX + RocketMQHeaders.TOPIC, String.class));
        builder.setType(message.getHeaders().get(RocketMQHeaders.PREFIX + RocketMQHeaders.TAGS, String.class));
        message.getHeaders().forEach(builder::putHeader);
        builder.removeHeader(RocketMQHeaders.PREFIX + RocketMQHeaders.TOPIC)
            .removeHeader(RocketMQHeaders.PREFIX + RocketMQHeaders.TAGS);
        return builder.build();
    }
}
