
package io.github.hyfsy.frame.message.rabbitmq;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.Exchange;
import org.springframework.amqp.core.Queue;

/**
 * only support for declare
 */
public class FastDeclareAmqpAdminV21 implements AmqpAdmin {
    public static final Object HOLDER = new Object();
    private static final Map<String, Object> queueCache = new ConcurrentHashMap<>();
    private static final Map<String, Object> exchangeCache = new ConcurrentHashMap<>();
    private static final Map<String, Object> bindingCache = new ConcurrentHashMap<>();
    private final AmqpAdmin admin;

    public FastDeclareAmqpAdminV21(AmqpAdmin admin) {
        this.admin = admin;
    }

    @Override
    public void declareExchange(Exchange exchange) {
        queueCache.computeIfAbsent(exchange.getName(), k -> {
            admin.declareExchange(exchange);
            return HOLDER;
        });
    }

    @Override
    public String declareQueue(Queue queue) {
        exchangeCache.computeIfAbsent(queue.getName(), k -> {
            String name = admin.declareQueue(queue);
            queue.setActualName(name);
            return HOLDER;
        });
        return queue.getActualName();
    }

    @Override
    public void declareBinding(Binding binding) {
        bindingCache.computeIfAbsent(binding.toString(), k -> {
            admin.declareBinding(binding);
            return HOLDER;
        });
    }

    // ------------------------------- wait develop ----------------------------------

    @Override
    public boolean deleteExchange(String exchangeName) {
        return admin.deleteExchange(exchangeName);
    }

    @Override
    public Queue declareQueue() {
        return admin.declareQueue();
    }

    @Override
    public boolean deleteQueue(String queueName) {
        return admin.deleteQueue(queueName);
    }

    @Override
    public void deleteQueue(String queueName, boolean unused, boolean empty) {
        admin.deleteQueue(queueName, unused, empty);
    }

    @Override
    public void purgeQueue(String queueName, boolean noWait) {
        admin.purgeQueue(queueName, noWait);
    }

    @Override
    public int purgeQueue(String queueName) {
        return admin.purgeQueue(queueName);
    }

    @Override
    public void removeBinding(Binding binding) {
        admin.removeBinding(binding);
    }

    @Override
    public Properties getQueueProperties(String queueName) {
        return admin.getQueueProperties(queueName);
    }

    @Override
    public void initialize() {
        admin.initialize();
    }
}
