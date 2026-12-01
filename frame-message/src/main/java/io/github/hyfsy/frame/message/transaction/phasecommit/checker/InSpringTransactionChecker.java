
package io.github.hyfsy.frame.message.transaction.phasecommit.checker;

import io.github.hyfsy.frame.message.transaction.MessageTransactionException;
import org.springframework.transaction.NoTransactionException;
import org.springframework.transaction.interceptor.TransactionInterceptor;

public class InSpringTransactionChecker implements MessageTransactionEnvironmentChecker {

    @Override
    public void check() throws MessageTransactionException {
        try {
            TransactionInterceptor.currentTransactionStatus();
            throw new MessageTransactionException("Spring transaction exist outside the message transaction");
        } catch (NoTransactionException e) {
            // not in spring tx, ignored
        }
    }
}
