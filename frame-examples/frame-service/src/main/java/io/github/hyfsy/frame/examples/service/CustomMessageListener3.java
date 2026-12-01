//
// package io.github.hyfsy.frame.examples.service;
//
// import org.springframework.stereotype.Component;
//
// import io.github.hyfsy.frame.message.listener.MessageListener;
//
// @Component
// public class CustomMessageListener3 {
//
//     @MessageListener(topic = "${spring.application.name}", type = "t3")
//     public void onMessage1(Msg3 message) {
//         System.out.println("receive message: " + message.getId() + " - " + message.getName());
//     }
//
//     @MessageListener(topic = "${spring.application.name}", type = "t4")
//     public Mess onMessage2(Msg4 message) {
//         System.out.println("receive message: " + message.getId() + " - " + message.getName());
//         return new Mess(8236, "reply1");
//     }
//
//     // @MessageListener(topic = "${spring.application.name}", type = "t5")
//     // public void onMessage3(List<Msg3> messages) {
//     //     for (Msg3 message : messages) {
//     //         System.out.println("receive message: " + message.getId() + " - " + message.getName());
//     //     }
//     // }
//
//     @MessageListener(topic = "${spring.application.name}", type = "t6")
//     public void onMessage4(String message) {
//         System.out.println("receive message: " + message);
//     }
//
//     public static class Msg3 extends AbstractMsg {
//         public Msg3() {
//         }
//         public Msg3(int id, String name) {
//             super(id, name);
//         }
//     }
//
//     public static class Msg4 extends AbstractMsg {
//         public Msg4() {
//         }
//         public Msg4(int id, String name) {
//             super(id, name);
//         }
//     }
//
//     public static class Msg5 extends AbstractMsg {
//         public Msg5() {
//         }
//         public Msg5(int id, String name) {
//             super(id, name);
//         }
//     }
// }
