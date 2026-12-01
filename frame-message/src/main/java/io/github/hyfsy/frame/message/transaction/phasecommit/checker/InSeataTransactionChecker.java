
package io.github.hyfsy.frame.message.transaction.phasecommit.checker;

import io.github.hyfsy.frame.message.transaction.MessageTransactionException;
import io.seata.core.context.RootContext;

public class InSeataTransactionChecker implements MessageTransactionEnvironmentChecker {

    @Override
    public void check() throws MessageTransactionException {
        boolean inSeataGlobalTransaction = RootContext.inGlobalTransaction();
        if (inSeataGlobalTransaction) {
            throw new MessageTransactionException("Seata global transaction exist outside the message transaction");
        }

        boolean inSeataGlobalLock = RootContext.requireGlobalLock();
        if (inSeataGlobalLock) {
            throw new MessageTransactionException("Seata global lock exist outside the message transaction");
        }
    }
}
