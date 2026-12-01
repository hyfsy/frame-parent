//
// package io.github.hyfsy.frame.examples.service;
//
// import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.springframework.stereotype.Component;
//
// @Component
// @RocketMQMessageListener(consumerGroup = "customConsumerGroup", topic = "${spring.application.name}",
//     selectorExpression = "t0")
// public class CustomMessageListener implements RocketMQListener<Mess> {
//
//     @Override
//     public void onMessage(Mess message) {
//         System.out.println("receive message: " + message.getId() + " - " + message.getName());
//     }
//
// }
