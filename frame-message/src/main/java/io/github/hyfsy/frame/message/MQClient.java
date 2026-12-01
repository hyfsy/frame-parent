
package io.github.hyfsy.frame.message;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransaction;

/**
 * 消息客户端
 */
public interface MQClient {

    /**
     * 发送消息
     * 
     * @param type 消息类型
     * @param payload 消息实体
     */
    default void send(String type, Object payload) throws MessageException {
        send(type, payload, null);
    }

    /**
     * 发送消息
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param headers 消息头
     */
    void send(String type, Object payload, Map<String, Object> headers) throws MessageException;

    /**
     * 发送异步消息
     *
     * @param type 消息类型
     * @param payload 消息实体
     */
    default <T> CompletableFuture<T> sendAsync(String type, Object payload) throws MessageException {
        return sendAsync(type, payload, null);
    }

    /**
     * 发送异步消息
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param headers 消息头
     */
    <T> CompletableFuture<T> sendAsync(String type, Object payload, Map<String, Object> headers)
        throws MessageException;

    /**
     * 发送批量消息
     *
     * @param type 消息类型
     * @param payloads 消息实体列表
     */
    default void sendBatch(String type, List<Object> payloads) throws MessageException {
        sendBatch(type, payloads, null);
    }

    /**
     * 发送批量消息
     *
     * @param type 消息类型
     * @param payloads 消息实体列表
     * @param headers 消息头
     */
    void sendBatch(String type, List<Object> payloads, Map<String, Object> headers) throws MessageException;

    /**
     * 发送异步批量消息
     *
     * @param type 消息类型
     * @param payloads 消息实体列表
     */
    default <T> CompletableFuture<T> sendBatchAsync(String type, List<Object> payloads) throws MessageException {
        return sendBatchAsync(type, payloads, null);
    }

    /**
     * 发送异步批量消息
     *
     * @param type 消息类型
     * @param payloads 消息实体列表
     * @param headers 消息头
     */
    <T> CompletableFuture<T> sendBatchAsync(String type, List<Object> payloads, Map<String, Object> headers)
        throws MessageException;

    /**
     * 发送延迟消息
     * 
     * @param type 消息类型
     * @param payload 消息实体
     * @param delay 延迟时间
     */
    default void sendDelay(String type, Object payload, Duration delay) throws MessageException {
        sendDelay(type, payload, null, delay);
    }

    /**
     * 发送延迟消息
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param headers 消息头
     * @param delay 延迟时间
     */
    void sendDelay(String type, Object payload, Map<String, Object> headers, Duration delay) throws MessageException;

    /**
     * 发送有序消息
     * 
     * @param type 消息类型
     * @param payload 消息实体
     * @param uniqueId hashKey进行queue的选择
     */
    default void sendOrder(String type, Object payload, Object uniqueId) throws MessageException {
        sendOrder(type, payload, null, uniqueId);
    }

    /**
     * 发送有序消息
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param headers 消息头
     * @param uniqueId hashKey进行queue的选择
     */
    void sendOrder(String type, Object payload, Map<String, Object> headers, Object uniqueId) throws MessageException;

    /**
     * 发送事务消息，需要配合{@link MessageTransaction}在事务消息环境中使用
     * 
     * @param type 消息类型
     * @param payload 消息实体
     */
    default void sendTransaction(String type, Object payload) throws MessageException {
        sendTransaction(type, payload, null);
    }

    /**
     * 发送事务消息，需要配合{@link MessageTransaction}在事务消息环境中使用
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param headers 消息头
     */
    void sendTransaction(String type, Object payload, Map<String, Object> headers) throws MessageException;

    /**
     * 发送消息rpc请求
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param responseType 响应消息类型
     * @return 响应消息
     */
    default <T> T invoke(String type, Object payload, Class<T> responseType) throws MessageException {
        return invoke(type, payload, null, responseType);
    }

    /**
     * 发送消息rpc请求
     *
     * @param type 消息类型
     * @param payload 消息实体
     * @param headers 消息头
     * @param responseType 响应消息类型
     * @return 响应消息
     */
    <T> T invoke(String type, Object payload, Map<String, Object> headers, Class<T> responseType)
        throws MessageException;
}
