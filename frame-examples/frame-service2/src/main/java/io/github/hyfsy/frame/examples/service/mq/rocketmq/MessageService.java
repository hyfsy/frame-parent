//
// package io.github.hyfsy.frame.examples.service.mq.rocketmq;
//
// import org.springframework.stereotype.Component;
// import org.springframework.transaction.annotation.Transactional;
//
// import io.github.hyfsy.frame.message.transaction.MessageTransactional;
//
// @Component
// public class MessageService {
//
//     // @Autowired
//     // private UserMapper userMapper;
//
//     @Transactional(rollbackFor = Exception.class)
//     @MessageTransactional(processor = MessMessageTransactionProcessor.class)
//     public void addUser(Integer id, String name) {
//
//         // Mess payload = new Mess(id, name);
//         // messageSender.sendTransaction("test", payload);
//
//         // int id = payload.getId();
//         // String name = payload.getName();
//         // userMapper.insert(new User(id, name));
//
//         // if (true) {
//         // throw new RuntimeException("add user failed");
//         // }
//         System.out.println("add user success");
//
//     }
// }
