
package io.github.hyfsy.frame.message.transaction;

/**
 * Resolution of {@link MessageTransactionProcessor}.
 */
public enum TransactionResolution {
    /**
     * Notify server that current transaction should be committed.
     */
    COMMIT,
    /**
     * Notify server that current transaction should be roll-backed.
     */
    ROLLBACK,
    /**
     * Notify the server that the state of this transaction is not sure. You should be cautious before return unknown
     * because the examination from the server will be performed periodically.
     */
    UNKNOWN
}
