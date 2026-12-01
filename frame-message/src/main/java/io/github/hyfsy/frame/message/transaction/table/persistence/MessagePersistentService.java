
package io.github.hyfsy.frame.message.transaction.table.persistence;

import io.github.hyfsy.frame.message.transaction.table.MessageIdentification;
import io.github.hyfsy.frame.message.transaction.table.TransactionMessage;

import java.util.Date;
import java.util.List;

public interface MessagePersistentService {

    MessageIdentification insert(TransactionMessage transactionMessage);

    List<MessageIdentification> list();

    TransactionMessage query(Long id);

    boolean tryLock(MessageIdentification messageIdentification);

    void ack(Long id);

    void nack(Long id, String reason);

    void reject(Long id, String reason);

    void clean(Date expireDate);

}
