//
// package io.github.hyfsy.frame.examples.service.mq.rabbitmq;
//
// import javax.annotation.Resource;
//
// import org.springframework.stereotype.Component;
//
// import io.github.hyfsy.frame.examples.service.mq.Payload;
// import io.github.hyfsy.frame.message.MQClient;
//
// @Component
// public class MessageService {
//
//     @Resource
//     private MQClient mqClient;
//
//     // @Transactional(rollbackFor = Exception.class)
//     public void addUser(Integer id, String name) {
//
//         mqClient.send("t1", new Payload.Msg1(id, name));
//
//         System.out.println("add user success");
//
//     }
// }
