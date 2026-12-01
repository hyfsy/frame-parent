
package io.github.hyfsy.frame.message.transaction.table;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.ClassUtils;

import io.github.hyfsy.frame.common.concurrent.NamedThreadFactory;
import io.github.hyfsy.frame.common.spi.SpiLoader;
import io.github.hyfsy.frame.common.util.ExceptionUtil;
import io.github.hyfsy.frame.message.*;
import io.github.hyfsy.frame.message.transaction.MessageTransactionProperties;
import io.github.hyfsy.frame.message.transaction.table.persistence.SnowflakeIdGenerator;
import io.github.hyfsy.frame.message.transaction.table.persistence.MessagePersistentService;
import io.github.hyfsy.frame.message.transaction.table.spi.TransactionMessageCustomizer;
import io.github.hyfsy.frame.message.transaction.table.process.Processor;
import io.github.hyfsy.frame.message.transaction.table.process.TaskProcessConfig;
import io.github.hyfsy.frame.message.transaction.table.process.TaskProcessDispatcher;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 基于DB的消息事务表实现
 */
public class TransactionTableMQClient extends MQClientDelegate implements InitializingBean, DisposableBean {

    private static final ThreadLocal<List<MessageHolder>> MTL = ThreadLocal.withInitial(ArrayList::new);
    private static final ThreadLocal<Boolean> SYNC_REGISTERED = new ThreadLocal<>();

    private final MessagePersistentService messagePersistentService;
    private final TransactionTemplate tjt;
    private final ObjectMapper mapper;
    private final MessageTransactionProperties.Table properties;
    private final String appName;
    private ScheduledExecutorService cleanExecutorService;

    private final TaskProcessDispatcher<MessageIdentification> dispatcher;
    private boolean tableNotExists;

    private final SnowflakeIdGenerator idGenerator;
    private final List<TransactionMessageCustomizer> customizers;

    public TransactionTableMQClient(MQClient delegate, MessagePersistentService messagePersistentService,
        TransactionTemplate tjt, ObjectMapper mapper, MessageTransactionProperties.Table properties, String appName) {
        super(delegate);
        this.messagePersistentService = messagePersistentService;
        this.tjt = tjt;
        this.mapper = mapper;
        this.properties = properties;
        this.appName = appName;
        TaskProcessConfig config = new TaskProcessConfig();
        config.setThreadPoolSize(properties.getThreadPoolSize());
        config.setNotifyInitialInterval(properties.getNotifyInterval());
        config.setNotifyInterval(properties.getNotifyInterval());
        this.dispatcher = new TaskProcessDispatcher<>(new MessageSendProcessor(), config);
        this.idGenerator = new SnowflakeIdGenerator();
        this.customizers = SpiLoader.load(TransactionMessageCustomizer.class);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        this.tableNotExists = !checkTableExists();
        if (this.properties.isCurrentClean()) {
            this.cleanExecutorService =
                Executors.newSingleThreadScheduledExecutor(new NamedThreadFactory("tx-table-clean-", 1));
            this.cleanExecutorService.scheduleWithFixedDelay(() -> {
                Loggers.MESSAGE.trace("clean persisted message");
                messagePersistentService.clean(new Date());
            }, 0, properties.getCleanInterval().toMillis(), TimeUnit.MILLISECONDS);
        }
        this.dispatcher.init();
    }

    @Override
    public void destroy() throws Exception {
        this.dispatcher.destroy();
        if (this.properties.isCurrentClean()) {
            this.cleanExecutorService.shutdown();
        }
    }

    @Override
    public void send(String type, Object payload) throws MessageException {
        if (tableNotExists) {
            getDelegate().send(type, payload);
            return;
        }
        send(type, payload, new HashMap<>());
    }

    @Override
    public void send(String type, Object payload, Map<String, Object> headers) throws MessageException {
        if (tableNotExists) {
            getDelegate().send(type, payload, headers);
            return;
        }
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            if (Loggers.MESSAGE.isTraceEnabled()) {
                Loggers.MESSAGE.trace("Save transaction message, type: {}, payload: {}, headers: {}", type, payload,
                    headers);
            }
            beginMessageTransactionIfNecessary();
            MTL.get().add(new MessageHolder(type, payload, headers));
        } else {
            // dispatcher.addTask(saveToDb(type, payload, headers));
            // 无事务，直接发送
            getDelegate().send(type, payload, headers);
        }
    }

    // TODO 考虑用注解启用？
    private void beginMessageTransactionIfNecessary() {
        if (SYNC_REGISTERED.get() == null) {
            TransactionSynchronizationManager.registerSynchronization(new MessagePersistenceSynchronization());
            SYNC_REGISTERED.set(true);
        }
    }

    // TODO batch
    private MessageIdentification saveToDb(String type, Object payload, Map<String, Object> headers) {

        String content;
        String header;
        try {
            content = mapper.writeValueAsString(payload);
            header = mapper.writeValueAsString(headers);
        } catch (JsonProcessingException e) {
            throw new MessageSendException("Failed to parse payload",
                MessageBuilder.of(appName).putHeaders(headers).setType(type).setPayload(payload).build(), e);
        }
        Timestamp now = new Timestamp(System.currentTimeMillis());

        TransactionMessage transactionMessage = new TransactionMessage();
        transactionMessage.setType(type);
        transactionMessage.setContent(content);
        transactionMessage.setContentType(payload.getClass().getName());
        transactionMessage.setHeaders(header);
        transactionMessage.setStatus(TransactionMessage.Status.WAIT_SEND);
        transactionMessage.setTraceId(null);
        transactionMessage.setEx(null);
        transactionMessage.setService(appName);
        transactionMessage.setRetryTime(0);
        transactionMessage.setSendType(null);
        transactionMessage.setExt(null);
        // TODO
        transactionMessage.setCreatorId(null);
        transactionMessage.setCreatedTimestamp(now);
        transactionMessage.setModifierId(null);
        transactionMessage.setModifiedTimestamp(now);
        transactionMessage.setRevision(0);
        transactionMessage.setDeleted(false);
        // SPI扩展点：落库前自定义消息参数
        for (TransactionMessageCustomizer customizer : customizers) {
            customizer.customize(transactionMessage);
        }
        // 兜底，兼容旧版本，没有customizer的情况
        if (transactionMessage.getId() == null) {
            try {
                transactionMessage.setId(idGenerator.nextId());
            } catch (Exception e) {
                transactionMessage.setId(System.currentTimeMillis());
            }
        }
        MessageIdentification messageIdentification = messagePersistentService.insert(transactionMessage);
        if (Loggers.MESSAGE.isTraceEnabled()) {
            Loggers.MESSAGE.trace("Save transaction message to db successfully, id: {}", messageIdentification.getId());
        }
        return messageIdentification;
    }

    private boolean checkTableExists() {
        try {
            messagePersistentService.query(0L);
            return true;
        } catch (Exception e) {
            // 不同数据库不一样，暂时注释
            // // BadSqlGrammarException -> SQLSyntaxErrorException
            // if (e.getCause().getMessage().matches("Table '(.*?)' doesn't exist")) {
            // Loggers.MESSAGE.warn("Transaction table doesn't exist, ignore related function");
            // return false;
            // }
            // throw e;
            Loggers.MESSAGE.warn("Transaction table doesn't exist, ignore related function");
            return false;
        }
    }

    // TODO 需要测试连接切换情况，suspend/resume
    private class MessagePersistenceSynchronization implements TransactionSynchronization {

        private final List<MessageIdentification> messageIdentifications = new ArrayList<>();

        @Override
        public void beforeCommit(boolean readOnly) {
            if (TransactionSynchronizationManager.isSynchronizationActive()) {
                List<MessageHolder> messageHolders = MTL.get();
                for (MessageHolder messageHolder : messageHolders) {
                    MessageIdentification messageIdentification =
                        saveToDb(messageHolder.getType(), messageHolder.getPayload(), messageHolder.getHeaders());
                    messageIdentifications.add(messageIdentification);
                }
            }
        }

        @Override
        public void afterCompletion(int status) {
            try {
                if (status == TransactionSynchronization.STATUS_COMMITTED) {
                    messageIdentifications.forEach(dispatcher::addTask);
                }
                messageIdentifications.clear();
            } finally {
                MTL.remove();
                SYNC_REGISTERED.remove();
            }
        }
    }

    private static class MessageHolder {
        private final String type;
        private final Object payload;
        private final Map<String, Object> headers;

        public MessageHolder(String type, Object payload, Map<String, Object> headers) {
            this.type = type;
            this.payload = payload;
            this.headers = headers;
        }

        public String getType() {
            return type;
        }

        public Object getPayload() {
            return payload;
        }

        public Map<String, Object> getHeaders() {
            return headers;
        }
    }

    private class MessageSendProcessor implements Processor<MessageIdentification> {

        @Override
        public void processFullTasks() {
            if (tableNotExists) {
                return;
            }
            Set<MessageIdentification> messageIdentifications = new HashSet<>(messagePersistentService.list());
            processTxMessage(messageIdentifications);
        }

        @Override
        public void processDeltaTasks(Set<MessageIdentification> messageIdentifications) {
            if (tableNotExists) {
                return;
            }
            processTxMessage(messageIdentifications);
        }

        private void processTxMessage(Set<MessageIdentification> messageIdentifications) {
            for (MessageIdentification messageIdentification : messageIdentifications) {
                Long messageId = messageIdentification.getId();
                try {
                    tjt.execute(status -> {
                        // TODO block
                        if (!messagePersistentService.tryLock(messageIdentification)) {
                            if (Loggers.MESSAGE.isDebugEnabled()) {
                                Loggers.MESSAGE.debug("Send transaction message try lock failed, id: {}, revision: {}",
                                    messageIdentification.getId(), messageIdentification.getRevision());
                            }
                            return null;
                        }
                        // TODO batch
                        TransactionMessage msg = messagePersistentService.query(messageId);
                        if (msg == null) {
                            return null;
                        }
                        try {
                            Object payload = mapper.readValue(msg.getContent(),
                                ClassUtils.forName(msg.getContentType(), getClass().getClassLoader()));
                            Map<String, Object> headers =
                                mapper.readValue(msg.getHeaders(), new TypeReference<Map<String, Object>>() {});
                            // TODO 抽出去
                            getDelegate().send(msg.getType(), payload, headers);
                            messagePersistentService.ack(messageId);
                            if (Loggers.MESSAGE.isDebugEnabled()) {
                                Loggers.MESSAGE.debug("Send transaction message success, id: {}, revision: {}",
                                        messageIdentification.getId(), messageIdentification.getRevision());
                            }
                        } catch (Exception e) {
                            int retryTime = msg.getRetryTime();
                            if (retryTime <= properties.getMaxRetryTime()) {
                                Loggers.MESSAGE.error("Send transaction message failed, wait to retry, id: {}, msg: {}",
                                    messageId, msg, e);
                                messagePersistentService.nack(messageId, ExceptionUtil.getExceptionStackTrace(e));
                            } else {
                                Loggers.MESSAGE.error("Send transaction message failed, id: {}, msg: {}", messageId,
                                    msg, e);
                                messagePersistentService.reject(messageId, ExceptionUtil.getExceptionStackTrace(e));
                            }
                        }
                        return null;
                    });
                } catch (TransactionException e) {
                    Loggers.MESSAGE.error("Send transaction message failed in transaction, id: {}, revision: {}",
                        messageIdentification.getId(), messageIdentification.getRevision(), e);
                }
                // catch (CannotAcquireLockException e) {
                //     if (Loggers.MESSAGE.isDebugEnabled()) {
                //         Loggers.MESSAGE.debug("Send transaction tryLock failed in transaction, id: {}, revision: {}, ignored current process",
                //                 messageIdentification.getId(), messageIdentification.getRevision(), e);
                //     }
                //     return; // 锁被其他线程抢到，直接结束，让抢到的线程处理这批数据
                // }
            }
        }
    }
}
