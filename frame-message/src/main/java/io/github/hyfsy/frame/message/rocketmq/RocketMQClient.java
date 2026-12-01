
package io.github.hyfsy.frame.message.rocketmq;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import io.github.hyfsy.frame.message.transaction.phasecommit.MessageTransaction;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.client.producer.SendStatus;
import org.apache.rocketmq.client.producer.TransactionSendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.util.Assert;

import io.github.hyfsy.frame.message.*;
import io.github.hyfsy.frame.message.transaction.MessageTransactionException;

// TODO 日志记到单独文件？ 异常日志记录？ 记录消息内容
public class RocketMQClient extends AbstractMQClient {

    private final RocketMQTemplate rocketMQTemplate;

    public RocketMQClient(String topic, RocketMQTemplate rocketMQTemplate) {
        super(topic);
        this.rocketMQTemplate = rocketMQTemplate;
    }

    @Override
    public void send(String type, Object payload, Map<String, Object> headers) throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        String destination = getDestination(message);
        SendResult result = rocketMQTemplate.syncSend(destination, convertSpringMessage(message));
        check(message, result);
        log(result);
    }

    @Override
    public <T> CompletableFuture<T> sendAsync(String type, Object payload, Map<String, Object> headers)
        throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        String destination = getDestination(message);
        SendCallbackCompletableFuture<T> callback = new SendCallbackCompletableFuture<>(message);
        rocketMQTemplate.asyncSend(destination, convertSpringMessage(message), callback);
        return callback;
    }

    @Override
    public void sendBatch(String type, List<Object> payloads, Map<String, Object> headers) throws MessageException {
        Assert.notEmpty(payloads, "payloads is empty");
        List<Message<?>> messages = new ArrayList<>();
        for (Object payload : payloads) {
            messages.add(buildMessage(type, payload, headers));
        }

        String destination = getDestination(messages.get(0)); // 多个取第一个
        SendResult result = rocketMQTemplate.syncSend(destination,
            messages.stream().map(this::convertSpringMessage).collect(Collectors.toList()));
        check(messages.get(0), result);
        log(result);
    }

    @Override
    public <T> CompletableFuture<T> sendBatchAsync(String type, List<Object> payloads, Map<String, Object> headers)
        throws MessageException {
        List<Message<?>> messages = new ArrayList<>();
        for (Object payload : payloads) {
            messages.add(buildMessage(type, payload, headers));
        }
        String destination = getDestination(messages.get(0)); // 多个取第一个
        SendCallbackCompletableFuture<T> callback = new SendCallbackCompletableFuture<>(messages.get(0));
        rocketMQTemplate.asyncSend(destination,
            messages.stream().map(this::convertSpringMessage).collect(Collectors.toList()), callback);
        return callback;
    }

    @Override
    public void sendDelay(String type, Object payload, Map<String, Object> headers, Duration delay)
        throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        String destination = getDestination(message);
        SendResult result =
            rocketMQTemplate.syncSendDelayTimeMills(destination, convertSpringMessage(message), delay.toMillis());
        check(message, result);
        log(result);
    }

    @Override
    public void sendOrder(String type, Object payload, Map<String, Object> headers, Object uniqueId)
        throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        String destination = getDestination(message);
        SendResult result =
            rocketMQTemplate.syncSendOrderly(destination, convertSpringMessage(message), String.valueOf(uniqueId));
        check(message, result);
        log(result);
    }

    @Override
    public void sendTransaction(String type, Object payload, Map<String, Object> headers) throws MessageException {

        MessageTransaction transaction = MessageTransaction.getTransaction(); // check tx env
        if (transaction.isExecuted()) {
            throw new MessageTransactionException("Can't invoke this method in business logic");
        }

        Message<?> message = buildMessage(type, payload, headers);
        String destination = getDestination(message);

        TransactionSendResult result =
            rocketMQTemplate.sendMessageInTransaction(destination, convertSpringMessage(message), null);
        check(message, result);
        log(result);
    }

    @Override
    public <T> T invoke(String type, Object payload, Map<String, Object> headers, Class<T> responseType)
        throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        String destination = getDestination(message);
        return rocketMQTemplate.sendAndReceive(destination, convertSpringMessage(message), responseType);
    }

    protected String getDestination(Message<?> message) {
        return message.getTopic() + ":" + message.getType();// + "topic:tag";
    }

    private void check(Message<?> message, SendResult result) throws MessageSendException {
        if (result.getSendStatus() != SendStatus.SEND_OK) {
            throw new MessageSendException(
                "Send message failed, status: " + result.getSendStatus() + ", result: " + result, message);
        }
    }

    private static void log(SendResult result) {
        Loggers.MESSAGE.info("send message success, result: {}", result);
    }

    private static class SendCallbackCompletableFuture<T> extends CompletableFuture<T> implements SendCallback {

        private final Message<?> message;

        public SendCallbackCompletableFuture(Message<?> message) {
            super();
            this.message = message;
        }

        @Override
        public void onSuccess(SendResult result) {
            if (result.getSendStatus() != SendStatus.SEND_OK) {
                // LOG.error("Send message failed, status: {}, result: {}", result.getSendStatus(), result);
                // TODO 是否也当成功，将result返回给用户自行判断？
                onException(new MessageSendException(
                    "Send message failed, status: " + result.getSendStatus() + ", result: " + result, message));
                return;
            }
            complete((T)result);
            log(result);
        }

        @Override
        public void onException(Throwable e) {
            completeExceptionally(e);
        }
    }
}
