
package io.github.hyfsy.frame.message.transaction.table;

import io.github.hyfsy.frame.message.transaction.MessageTransactionProperties;
import io.github.hyfsy.frame.message.transaction.table.persistence.MessagePersistentService;
import org.springframework.transaction.support.TransactionTemplate;

import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.MQClientWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;

public class TransactionTableMQClientWrapper implements MQClientWrapper {

    private final MessagePersistentService           messagePersistentService;
    private final TransactionTemplate                tjt;
    private final ObjectMapper                       mapper;
    private final MessageTransactionProperties.Table properties;
    private final String                             appName;

    public TransactionTableMQClientWrapper(MessagePersistentService messagePersistentService, TransactionTemplate tjt,
        ObjectMapper mapper, MessageTransactionProperties.Table properties, String appName) {
        this.messagePersistentService = messagePersistentService;
        this.tjt = tjt;
        this.mapper = mapper;
        this.properties = properties;
        this.appName = appName;
    }

    @Override
    public MQClient wrap(MQClient client) {
        return new TransactionTableMQClient(client, messagePersistentService, tjt, mapper, properties, appName);
    }
}
