
package io.github.hyfsy.frame.message;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class MQClientDelegate implements MQClient {

    private final MQClient delegate;

    public MQClientDelegate(MQClient delegate) {
        this.delegate = delegate;
    }

    @Override
    public void send(String type, Object payload) throws MessageException {
        delegate.send(type, payload);
    }

    @Override
    public <T> CompletableFuture<T> sendAsync(String type, Object payload) throws MessageException {
        return delegate.sendAsync(type, payload);
    }

    @Override
    public void sendBatch(String type, List<Object> payloads) throws MessageException {
        delegate.sendBatch(type, payloads);
    }

    @Override
    public <T> CompletableFuture<T> sendBatchAsync(String type, List<Object> payloads) throws MessageException {
        return delegate.sendBatchAsync(type, payloads);
    }

    @Override
    public void sendDelay(String type, Object payload, Duration delay) throws MessageException {
        delegate.sendDelay(type, payload, delay);
    }

    @Override
    public void sendOrder(String type, Object payload, Object uniqueId) throws MessageException {
        delegate.sendOrder(type, payload, uniqueId);
    }

    @Override
    public void sendTransaction(String type, Object payload) throws MessageException {
        delegate.sendTransaction(type, payload);
    }

    @Override
    public <T> T invoke(String type, Object payload, Class<T> responseType) throws MessageException {
        return delegate.invoke(type, payload, responseType);
    }

    @Override
    public void send(String type, Object payload, Map<String, Object> headers) throws MessageException {
        delegate.send(type, payload, headers);
    }

    @Override
    public <T> CompletableFuture<T> sendAsync(String type, Object payload, Map<String, Object> headers)
        throws MessageException {
        return delegate.sendAsync(type, payload, headers);
    }

    @Override
    public void sendBatch(String type, List<Object> payloads, Map<String, Object> headers) throws MessageException {
        delegate.sendBatch(type, payloads, headers);
    }

    @Override
    public <T> CompletableFuture<T> sendBatchAsync(String type, List<Object> payloads, Map<String, Object> headers)
        throws MessageException {
        return delegate.sendBatchAsync(type, payloads, headers);
    }

    @Override
    public void sendDelay(String type, Object payload, Map<String, Object> headers, Duration delay)
        throws MessageException {
        delegate.sendDelay(type, payload, headers, delay);
    }

    @Override
    public void sendOrder(String type, Object payload, Map<String, Object> headers, Object uniqueId)
        throws MessageException {
        delegate.sendOrder(type, payload, headers, uniqueId);
    }

    @Override
    public void sendTransaction(String type, Object payload, Map<String, Object> headers) throws MessageException {
        delegate.sendTransaction(type, payload, headers);
    }

    @Override
    public <T> T invoke(String type, Object payload, Map<String, Object> headers, Class<T> responseType)
        throws MessageException {
        return delegate.invoke(type, payload, headers, responseType);
    }

    public MQClient getDelegate() {
        return delegate;
    }
}
