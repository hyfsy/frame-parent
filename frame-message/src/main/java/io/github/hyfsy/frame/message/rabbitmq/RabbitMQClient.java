
package io.github.hyfsy.frame.message.rabbitmq;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import io.github.hyfsy.frame.message.rabbitmq.exception.MessageSendNackException;
import io.github.hyfsy.frame.message.rabbitmq.exception.MessageSendReturnedException;
import io.github.hyfsy.frame.message.rabbitmq.util.RabbitUtil;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.lang.Nullable;
import org.springframework.util.ClassUtils;

import io.github.hyfsy.frame.message.*;

// TODO 交換機不存在的情況会导致channel关闭，但不会通知到 confirms-returns，需要自行监听 ChannelListener
public class RabbitMQClient extends AbstractMQClient {

    // private AsyncRabbitTemplate asyncRabbitTemplate;
    private final EnhancedRabbitMessagingTemplate enhancedRabbitMessagingTemplate;

    private boolean confirmsEnabled = true;
    private int confirmsTimeoutMillis = RabbitMQConstants.DEFAULT_CONFIRMS_TIMEOUT_MILLIS;

    public RabbitMQClient(String topic, EnhancedRabbitMessagingTemplate enhancedRabbitMessagingTemplate) {
        super(topic);
        this.enhancedRabbitMessagingTemplate = enhancedRabbitMessagingTemplate;
    }

    @Override
    public void send(String type, Object payload, Map<String, Object> headers) throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        if (isConfirmsEnabled() && CompatibleUtil.enableCorrelationDataCapability()) {
            invokeWithinConfirms(message, cd -> {
                enhancedRabbitMessagingTemplate.convertAndSend(message.getTopic(), message.getType(),
                    message.getPayload(), message.getHeaders(), cd);
                return null;
            });
        } else {
            enhancedRabbitMessagingTemplate.convertAndSend(message.getTopic(), message.getType(), message.getPayload(),
                message.getHeaders());
            log(message);
        }
    }

    @Override
    public <T> CompletableFuture<T> sendAsync(String type, Object payload, Map<String, Object> headers)
        throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        if (isConfirmsEnabled() && CompatibleUtil.enableCorrelationDataCapability()) {
            return asyncInvokeWithinConfirms(message, cd -> {
                // TODO async ?
                enhancedRabbitMessagingTemplate.convertAndSend(message.getTopic(), message.getType(),
                    message.getPayload(), message.getHeaders(), cd);
                return null;
            });
        } else {
            return CompletableFuture.supplyAsync(() -> {
                enhancedRabbitMessagingTemplate.convertAndSend(message.getTopic(), message.getType(),
                    message.getPayload(), message.getHeaders());
                log(message);
                return null;
            });
        }
    }

    @Override
    public void sendBatch(String type, List<Object> payloads, Map<String, Object> headers) throws MessageException {
        // AmqpHeaders.MESSAGE_COUNT
        throw new UnsupportedOperationException("Only support in spring-rabbit 2.2");
    }

    @Override
    public <T> CompletableFuture<T> sendBatchAsync(String type, List<Object> payloads, Map<String, Object> headers)
        throws MessageException {
        // BatchingRabbitTemplate
        // AmqpHeaders.MESSAGE_COUNT
        throw new UnsupportedOperationException("Only support in spring-rabbit 2.2");
    }

    @Override
    public void sendDelay(String type, Object payload, Map<String, Object> headers, Duration delay)
        throws MessageException {
        if (headers == null) {
            headers = new HashMap<>();
        }
        headers.put(RabbitMQConstants.ExtHeader.DELAY, delay.toMillis());
        send(type, payload, headers);
    }

    @Override
    public void sendOrder(String type, Object payload, Map<String, Object> headers, Object uniqueId)
        throws MessageException {
        // published on a single connection or channel
        // consumer redelivered=false
        // consumer exclusive=true on a queue, responsible to register a new one
        // queue x-single-active-consumer=true 会自动切换consumer，无需 consumer 的 exclusive=true
        // consumer 有并发度设置
        throw new UnsupportedOperationException();
    }

    @Override
    public void sendTransaction(String type, Object payload, Map<String, Object> headers) throws MessageException {
        throw new UnsupportedOperationException();
    }

    @Override
    public <T> T invoke(String type, Object payload, Map<String, Object> headers, Class<T> responseType)
        throws MessageException {
        Message<?> message = buildMessage(type, payload, headers);
        T response = enhancedRabbitMessagingTemplate.convertSendAndReceive(getTopic(), type,
            convertSpringMessage(message), responseType);
        log(message);
        return response;
    }

    public boolean isConfirmsEnabled() {
        return confirmsEnabled;
    }

    public void setConfirmsEnabled(boolean confirmsEnabled) {
        this.confirmsEnabled = confirmsEnabled;
    }

    public int getConfirmsTimeoutMillis() {
        return confirmsTimeoutMillis;
    }

    public void setConfirmsTimeoutMillis(int confirmsTimeoutMillis) {
        this.confirmsTimeoutMillis = confirmsTimeoutMillis;
    }

    private void log(Message<?> message) {
        Loggers.MESSAGE.info("send message success, topic: {}, message: {}", getTopic(), message);
    }

    private <T> T invokeWithinConfirms(Message<?> message, OperationsInvoker<T> invoker) {
        try {
            CompletableFuture<T> future = asyncInvokeWithinConfirms(message, invoker);
            return future.get(getConfirmsTimeoutMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new MessageSendException("Message await confirm interrupted", message, e);
        } catch (ExecutionException e) {
            throw new MessageSendException("Message await confirm execution failed", message, e);
        } catch (TimeoutException e) {
            throw new MessageSendException("Message await confirm timeout", message, e);
        }
    }

    private <T> CompletableFuture<T> asyncInvokeWithinConfirms(Message<?> message, OperationsInvoker<T> invoker) {
        CorrelationData cd = new CorrelationData(UUID.randomUUID().toString());
        T value = invoker.doInConfirms(cd);
        return cd.getFuture().completable().thenApply(confirm -> {
            if (cd.getReturnedMessage() != null && !RabbitUtil.returnsCheckIgnored(cd.getReturnedMessage())) {
                throw new MessageSendReturnedException("Message returned", message);
            }
            if (!confirm.isAck() && !RabbitUtil.confirmsCheckIgnored(cd.getReturnedMessage())) {
                throw new MessageSendNackException("Negative acknowledgment received", message);
            }
            return value;
        }).thenApply(v -> {
            log(message);
            return v;
        });
    }

    @FunctionalInterface
    interface OperationsInvoker<T> {

        @Nullable
        T doInConfirms(CorrelationData cd);

    }

    private static class CompatibleUtil {
        private static Boolean enableCorrelationDataCapability;

        /**
         * 处理低版本 Spring-Rabbit CorrelationData 包路径迁移导致的兼容问题
         * <p>
         * 需要用户在低版本项目内手动加上高版本的 {@link CorrelationData} 类，防止启动报错
         *
         * @return 低版本 Spring-Rabbit 禁用发布确认的逻辑
         */
        public static boolean enableCorrelationDataCapability() {
            if (enableCorrelationDataCapability == null) {
                enableCorrelationDataCapability =
                    !ClassUtils.isPresent("org.springframework.amqp.rabbit.support.CorrelationData",
                        CompatibleUtil.class.getClassLoader());
            }
            return enableCorrelationDataCapability;
        }
    }
}
