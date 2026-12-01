//
// package io.github.hyfsy.frame.examples.service.mq.rocketmq;
//
// import java.time.Duration;
// import java.util.Arrays;
// import java.util.List;
// import java.util.concurrent.ExecutionException;
// import java.util.concurrent.Future;
//
// import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
// import org.apache.rocketmq.spring.autoconfigure.RocketMQProperties;
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.apache.rocketmq.spring.core.RocketMQTemplate;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.messaging.Message;
// import org.springframework.messaging.support.MessageBuilder;
// import org.springframework.stereotype.Component;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
// import io.github.hyfsy.frame.examples.service.mq.Payload;
// import io.github.hyfsy.frame.message.MQClient;
// import io.github.hyfsy.frame.message.listener.MQMessageListener;
// import io.github.hyfsy.frame.message.listener.MessageListener;
// import com.fasterxml.jackson.databind.ObjectMapper;
//
// @Component
// public class RocketTests {
//
//     @RestController
//     @RequestMapping("rocket")
//     public static class Apis {
//
//         @SpringApplicationName
//         private String app;
//
//         @Autowired
//         private RocketMQProperties properties;
//         @Autowired
//         private MQClient mqClient;
//         @Autowired
//         private RocketMQTemplate rocketMQTemplate;
//         @Autowired
//         private MessageService messageService;
//
//         @GetMapping("/0")
//         public void s0() {
//             String destination = app + ":t0"; // :tag
//             Payload.Msg1 obj = new Payload.Msg1(0, "z0");
//             Message<Payload.Msg1> message = MessageBuilder.withPayload(obj).setHeader("test", 1).build();
//             // rocketMQTemplate.sendMessageInTransaction(destination, message, 1);
//             rocketMQTemplate.syncSend(destination, message);
//         }
//
//         @RequestMapping("/send/{id}")
//         public void _send(@PathVariable("id") Integer id) {
//             mqClient.send("type", "1");
//         }
//
//         @GetMapping("/tx")
//         public void sTx() {
//             try {
//                 messageService.addUser(3, "tx");
//             } catch (Exception e) {
//                 e.printStackTrace();
//             }
//         }
//
//         @GetMapping("/5")
//         public void s5() {
//             Payload.Msg3 obj = new Payload.Msg3(5, "zs5");
//             mqClient.sendOrder("t3", obj, "1");
//             System.out.println("sendOrder");
//             Future<?> future = mqClient.sendAsync("t3", obj);
//             System.out.println("sendAsync");
//             try {
//                 Object o = future.get();
//             } catch (InterruptedException e) {
//                 e.printStackTrace();
//             } catch (ExecutionException e) {
//                 e.printStackTrace();
//             }
//             mqClient.sendDelay("t3", obj, Duration.ofSeconds(5));
//             System.out.println("sendDelay");
//             mqClient.sendBatch("t3", Arrays.asList(obj, obj));
//             System.out.println("sendBatch");
//             Future<?> future1 = mqClient.sendBatchAsync("t3", Arrays.asList(obj, obj));
//             System.out.println("sendBatchAsync");
//             try {
//                 Object o = future1.get();
//             } catch (InterruptedException e) {
//                 e.printStackTrace();
//             } catch (ExecutionException e) {
//                 e.printStackTrace();
//             }
//         }
//
//         @GetMapping("/6")
//         public void s6() throws Exception {
//             Payload.Msg5 obj = new Payload.Msg5(5, "zs5");
//             String s = new ObjectMapper().writeValueAsString(obj);
//             mqClient.send("t6", s);
//         }
//
//          // @Autowired(required = false)
//          // private RocketMQGovernanceProperties rocketMQGovernanceProperties;
//          //
//          // @GetMapping("/refresh")
//          // public void refresh() throws Exception {
//          // System.out.println(rocketMQGovernanceProperties.isEnabled());
//          // }
//     }
//
//     @Component
//     public static class Listeners {
//         @Component
//         @RocketMQMessageListener(consumerGroup = "customConsumerGroup", topic = "${spring.application.name}",
//             selectorExpression = "t0")
//         public static class CustomMessageListener implements RocketMQListener<Payload.Msg1> {
//
//             @Override
//             public void onMessage(Payload.Msg1 message) {
//                 System.out.println("receive message: " + message.getId() + " - " + message.getName());
//             }
//
//         }
//
//         @Component
//         @MessageListener(topic = "${spring.application.name}", type = "t1||t11")
//         public static class CustomMessageListener1 implements RocketMQListener<Payload.Msg1> {
//
//             @Override
//             public void onMessage(Payload.Msg1 message) {
//                 System.out.println("receive message: " + message.getId() + " - " + message.getName());
//             }
//
//         }
//
//         @Component
//         @MessageListener(topic = "${spring.application.name}", type = "t2||t22")
//         public static class CustomMessageListener2 implements MQMessageListener<Payload.Msg2> {
//
//             @Override
//             public void onMessage(Payload.Msg2 message) {
//                 System.out.println("receive message: " + message.getId() + " - " + message.getName());
//             }
//
//         }
//
//         @MessageListener(topic = "${spring.application.name}", type = "t3")
//         public void onMessage1(Payload.Msg3 message) {
//             System.out.println("receive message: " + message.getId() + " - " + message.getName());
//         }
//
//         @MessageListener(topic = "${spring.application.name}", type = "t4")
//         public Payload.Msg1 onMessage2(Payload.Msg4 message) {
//             System.out.println("receive message: " + message.getId() + " - " + message.getName());
//             return new Payload.Msg1(8236, "reply1");
//         }
//
//         @MessageListener(topic = "${spring.application.name}", type = "t5")
//         public void onMessage3(List<Payload.Msg3> messages) {
//             for (Payload.Msg3 message : messages) {
//                 System.out.println("receive message: " + message.getId() + " - " + message.getName());
//             }
//         }
//
//         @MessageListener(topic = "${spring.application.name}", type = "t6")
//         public void onMessage4(String message) {
//             System.out.println("receive message: " + message);
//         }
//
//     }
// }
