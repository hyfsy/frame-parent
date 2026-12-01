//
// package io.github.hyfsy.frame.examples.service;
//
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.springframework.stereotype.Component;
//
// import io.github.hyfsy.frame.message.listener.MessageListener;
//
// @Component
// @MessageListener(topic = "${spring.application.name}", type = "t1||t11")
// public class CustomMessageListener1 implements RocketMQListener<Mess> {
//
//     @Override
//     public void onMessage(Mess message) {
//         System.out.println("receive message: " + message.getId() + " - " + message.getName());
//     }
//
// }
