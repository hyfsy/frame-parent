
package io.github.hyfsy.frame.message.transaction.table.spi;

import io.github.hyfsy.frame.message.transaction.table.TransactionMessage;

public interface TransactionMessageCustomizer {

    void customize(TransactionMessage transactionMessage);

}
