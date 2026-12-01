
package io.github.hyfsy.frame.message.transaction.phasecommit.checker;

import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransaction;
import io.github.hyfsy.frame.message.transaction.MessageTransactionException;

public class MessageTransactionLoopNestedChecker implements MessageTransactionEnvironmentChecker {
    @Override
    public void check() throws MessageTransactionException {
        if (MessageTransaction.inMessageTransaction()) {
            throw new MessageTransactionException("Message transaction loop nested");
        }
    }
}
