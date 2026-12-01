//
// package io.github.hyfsy.frame.examples.service;
//
// import io.github.hyfsy.frame.message.listener.MQMessageListener;
// import io.github.hyfsy.frame.message.listener.MessageListener;
// import org.springframework.stereotype.Component;
//
// @Component
// @MessageListener(topic = "${spring.application.name}", type = "t2||t22")
// public class CustomMessageListener2 implements MQMessageListener<CustomMessageListener2.Msg2> {
//
//     @Override
//     public void onMessage(Msg2 message) {
//         System.out.println("receive message: " + message.getId() + " - " + message.getName());
//     }
//
//     public static class Msg2 extends AbstractMsg {
//         public Msg2() {
//         }
//         public Msg2(int id, String name) {
//             super(id, name);
//         }
//     }
// }
