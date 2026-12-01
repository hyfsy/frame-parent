//
// package io.github.hyfsy.frame.examples.service.mq.rabbitmq;
//
// import java.nio.charset.StandardCharsets;
// import java.time.Duration;
// import java.util.ArrayList;
// import java.util.Arrays;
// import java.util.List;
//
// import javax.annotation.Resource;
//
// import org.springframework.amqp.ImmediateRequeueAmqpException;
// import org.springframework.amqp.core.*;
// import org.springframework.amqp.rabbit.annotation.RabbitListener;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.stereotype.Component;
// import org.springframework.web.bind.annotation.PathVariable;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;
//
// import com.alibaba.fastjson.JSONObject;
// import io.github.hyfsy.frame.core.route.RouteContext;
// import io.github.hyfsy.frame.examples.service.mq.Payload;
// import io.github.hyfsy.frame.message.MQClient;
// import io.github.hyfsy.frame.message.listener.MQMessageListener;
// import io.github.hyfsy.frame.message.listener.MQReplyMessageListener;
// import io.github.hyfsy.frame.message.listener.MessageListener;
//
// @Component
// public class RabbitTests {
//
//     @Configuration
//     public static class DeclaresConfiguration {
//
//         // @Bean
//         public Declarables declarables(Exchange rootExchange) {
//
//             int max = 15;
//             List<Declarable> decs = new ArrayList<>();
//             for (int i = 1; i <= max; i++) {
//                 Queue q = new Queue("t" + i);
//                 Binding b = BindingBuilder.bind(q).to(rootExchange).with(q.getName()).noargs();
//                 decs.add(q);
//                 decs.add(b);
//             }
//
//             return new Declarables(decs);
//         }
//
//     }
//
//     // curl http://localhost:8081/rabbitmq/send/1
//     @RestController
//     @RequestMapping("/rabbitmq")
//     public static class Apis {
//
//         @Resource
//         private MQClient mqClient;
//         @Resource
//         private MessageService messageService;
//
//         @RequestMapping("/send/{id}")
//         public void _send(@PathVariable("id") Integer id) throws Exception {
//             Class<?> clazz = null;
//             try {
//                 clazz = Class.forName("io.github.hyfsy.frame.examples.service.mq.Payload$Msg" + id);
//             } catch (ClassNotFoundException e) {
//                 System.out.println("message not exists: " + e.getMessage());
//                 return;
//             }
//             Object msg = clazz.getConstructor(int.class, String.class).newInstance(id, "zs" + id);
//             mqClient.send("t" + id, msg);
//         }
//
//         @RequestMapping("/invoke")
//         public void _invoke() throws Exception {
//             int id = 9;
//             Class<?> clazz = null;
//             try {
//                 clazz = Class.forName("io.github.hyfsy.frame.examples.service.mq.Payload$Msg" + id);
//             } catch (ClassNotFoundException e) {
//                 System.out.println("message not exists: " + e.getMessage());
//                 return;
//             }
//             Object msg = clazz.getConstructor(int.class, String.class).newInstance(id, "zs" + id);
//             Payload.Msg8 msg8 = mqClient.invoke("t" + id, msg, Payload.Msg8.class);
//             System.out.println("receive: " + msg8);
//         }
//
//         @RequestMapping("/delay")
//         public void _delay() throws Exception {
//             int id = 10;
//             Payload.AbstractMsg msg = getMsg(id);
//             System.out.println("delay send time: " + System.currentTimeMillis());
//             mqClient.sendDelay("t" + id, msg, Duration.ofMillis(5000));
//         }
//
//         @RequestMapping("/tx")
//         public void _tx() throws Exception {
//             int id = 1;
//             Payload.AbstractMsg msg = getMsg(id);
//             mqClient.send("t" + id, msg);
//             messageService.addUser(id, "zs" + id);
//             mqClient.send("t" + id, msg);
//         }
//
//         @RequestMapping("/route")
//         public void _route() throws Exception {
//             int id = 11;
//             Payload.AbstractMsg msg = getMsg(id);
//             System.out.println("send t" + id + ": " + RouteContext.get().getRouteData());
//             mqClient.send("t" + id, msg);
//         }
//
//         @RequestMapping("/type/{type}")
//         public void _type(@PathVariable("type") String type,
//             @RequestParam(required = false, defaultValue = "1") Integer id) throws Exception {
//             Object payload = null;
//             // /type/msg?id=1
//             if ("msg".equals(type)) {
//                 payload = getMsg(id);
//             }
//             // /type/str?id=6
//             else if ("str".equals(type)) {
//                 Payload.AbstractMsg msg = getMsg(id);
//                 payload = JSONObject.toJSONString(msg);
//             }
//             // /type/byte?id=7
//             // TODO 不支持
//             else if ("byte".equals(type)) {
//                 Payload.AbstractMsg msg = getMsg(id);
//                 payload = JSONObject.toJSONString(msg).getBytes(StandardCharsets.UTF_8);
//             }
//             // /type/json?id=13
//             else if ("json".equals(type)) {
//                 Payload.AbstractMsg msg = getMsg(id);
//                 payload = JSONObject.parseObject(JSONObject.toJSONString(msg));
//             }
//             mqClient.send("t" + id, payload);
//         }
//
//         private Payload.AbstractMsg getMsg(int id) {
//             return new Payload.Msg1(id, "zs" + id);
//         }
//
//     }
//
//     @Component
//     public static class Listeners {
//
//         @RabbitListener(queues = "t1")
//         public void t1(Message message) {
//             System.out.println("t1 receive message: " + message);
//         }
//
//         @MessageListener(type = "t2")
//         public void t2(Message message) {
//             System.out.println("t2 receive message: " + message);
//         }
//
//         @MessageListener(type = "t3")
//         public void t3(org.springframework.messaging.Message<Payload.Msg3> message) {
//             System.out.println("t3 receive message: " + message);
//         }
//
//         @MessageListener(type = "t4")
//         public void t4(io.github.hyfsy.frame.message.Message<Payload.Msg4> message) {
//             System.out.println("t4 receive message: " + message);
//         }
//
//         @MessageListener(type = "t5")
//         public void t5(Payload.Msg5 message) {
//             System.out.println("t5 receive message: " + message);
//         }
//
//         @MessageListener(type = "t6")
//         public void t6(String message) {
//             System.out.println("t6 receive message: " + message);
//         }
//
//         @MessageListener(type = "t7")
//         public void t7(byte[] message) {
//             System.out.println("t7 receive message: " + Arrays.toString(message));
//         }
//
//         @Component
//         @MessageListener(type = "t8")
//         public static class L8 implements MQMessageListener<Payload.Msg8> {
//
//             @Override
//             public void onMessage(Payload.Msg8 message) {
//                 System.out.println("t8 receive message: " + message);
//             }
//         }
//
//         @Component
//         @MessageListener(type = "t9")
//         public static class L9 implements MQReplyMessageListener<Payload.Msg9, Payload.Msg8> {
//
//             @Override
//             public Payload.Msg8 onMessage(Payload.Msg9 message) {
//                 System.out.println("t9 receive message: " + message);
//                 return new Payload.Msg8(message.getId(), "reply: " + message.getName());
//             }
//         }
//
//         @MessageListener(type = "t10")
//         public void t10(Message message) {
//             System.out.println("t10 delay received time: " + System.currentTimeMillis() + ", message: " + message);
//         }
//
//         @MessageListener(type = "t11")
//         public void t11(Message message) {
//             System.out.println("t11 route received: " + RouteContext.get().getRouteData());
//         }
//
//         @MessageListener(type = "t12")
//         public void t12(Message message) {
//             System.out.println("start ex: " + System.currentTimeMillis() / 1000);
//             if (true) {
//                 // throw new RuntimeException("manual ex");
//                 throw new ImmediateRequeueAmqpException("ImmediateRequeueAmqpException");
//             }
//         }
//
//         @MessageListener(type = "t13")
//         public void t13(JSONObject jsonObj) {
//             System.out.println("t13 receive message: " + jsonObj);
//         }
//
//         // 接收不同类发出去的消息，测试pojo类型转换是否支持
//         @MessageListener(type = "t14")
//         public void t14(Payload.Msg1 msg) {
//             System.out.println("t14 receive message: " + msg);
//         }
//
//     }
//
// }
