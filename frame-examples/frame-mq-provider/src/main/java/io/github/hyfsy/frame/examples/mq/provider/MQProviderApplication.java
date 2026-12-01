
package io.github.hyfsy.frame.examples.mq.provider;

import java.util.List;

import org.springframework.amqp.core.Declarable;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.Exchange;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.hyfsy.frame.message.MQClient;
import io.github.hyfsy.frame.message.rabbitmq.util.Topology;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8085/send/1
 * <p>
 * -javaagent:C:\\Users\\user\\oneagent\\core\\oneagent@0.0.2-SNAPSHOT\\one-java-agent.jar
 */
@SpringBootApplication
public class MQProviderApplication {

    public static void main(String[] args) throws Exception {
        SpringApplication.run(MQProviderApplication.class, args);
    }

    @Configuration
    public static class MQConfiguration {
        @Bean
        public Declarables declarablesList(Exchange rootExchange) {
            List<Declarable> links = Topology.create(rootExchange).linkTopicExchange("ROOT.trail.exchange", e -> {
                e.linkQueue("ROOT.trail.exchange.queue");
            }).link();
            return new Declarables(links);
        }
    }

    // http://localhost:8086/send/1
    @RestController
    public static class Api {

        @Autowired
        private MQClient mqClient;

        @RequestMapping("/send/1")
        public void aaa() {
            mqClient.send("trail.exchange.queue", "xxx");
        }

    }
}
