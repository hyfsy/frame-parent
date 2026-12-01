
package io.github.hyfsy.frame.message.transaction;

import io.github.hyfsy.frame.message.Message;

public class NoOpMessageTransactionProcessor implements MessageTransactionProcessor<Object> {

    @Override
    public String type() {
        throw new UnsupportedOperationException("NOOP");
    }

    @Override
    public Object createMessagePayload(Object[] args) {
        throw new UnsupportedOperationException("NOOP");
    }

    @Override
    public TransactionResolution checkLocalTransaction(Message<Object> message) {
        throw new UnsupportedOperationException("NOOP");
    }
}
