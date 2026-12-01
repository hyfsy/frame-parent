
package io.github.hyfsy.frame.examples.mq.consumer;

import org.springframework.amqp.core.Message;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.message.listener.MessageListener;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8085/send/1
 * <p>
 * -javaagent:C:\\Users\\user\\oneagent\\core\\oneagent@0.0.2-SNAPSHOT\\one-java-agent.jar
 */
@SpringBootApplication
public class MQConsumerApplication {

    public static void main(String[] args) throws Exception {
        SpringApplication.run(MQConsumerApplication.class, args);
    }

    @Configuration
    public static class MQConfiguration {
        // @Bean
        // public Declarables declarablesList(Exchange rootExchange) {
        //     String exchangeName = "trail.exchange";
        //     String routingKey = "trail.exchange.#";
        //     String queueName = "trail.exchange.queue";
        //     Exchange trail = ExchangeBuilder.topicExchange(exchangeName).build();
        //     Binding b1 = BindingBuilder.bind(trail).to(rootExchange).with(routingKey).noargs();
        //     Queue q1 = QueueBuilder.durable(queueName).build();
        //     Binding b2 = BindingBuilder.bind(q1).to(trail).with(queueName).noargs();
        //     return new Declarables(Arrays.asList(trail, b1, q1, b2));
        // }
    }

    @MessageListener(type = "trail.exchange.queue")
    public void handle(Message message) {
        System.out.println("receive: " + message);
    }
}
