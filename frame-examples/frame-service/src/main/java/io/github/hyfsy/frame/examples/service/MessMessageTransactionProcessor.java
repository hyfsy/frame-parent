//
// package io.github.hyfsy.frame.examples.service;
//
// import io.github.hyfsy.frame.message.Message;
// import io.github.hyfsy.frame.message.transaction.MessageTransactionProcessor;
// import io.github.hyfsy.frame.message.transaction.TransactionResolution;
// import org.springframework.stereotype.Component;
//
// @Component
// public class MessMessageTransactionProcessor implements MessageTransactionProcessor<Mess> {
//
//     // @Autowired
//     // private UserMapper userMapper;
//
//     @Override
//     public String type() {
//         return "test"; // 消息类型
//     }
//
//     @Override
//     public Mess createMessagePayload(Object[] args) { // 注解注释的方法参数
//         return new Mess((int)args[0], (String)args[1]);
//     }
//
//     // @Deprecated
//     // @Transactional(rollbackFor = Exception.class)
//     // @Override
//     // public TransactionResolution executeLocalTransaction(Mess payload, Object[] args) {
//     // int id = payload.getId();
//     // String name = payload.getName();
//     // // userMapper.insert(new User(id, name));
//     // System.out.println("add user success");
//     // return TransactionResolution.COMMIT;
//     // }
//
//     @Override
//     public TransactionResolution checkLocalTransaction(Message<Mess> message) {
//         int id = message.getPayload().getId();
//         boolean exist = true;
//         // exist = userMapper.find(id) != null;
//         if (exist) {
//             System.out.println("check add user success");
//             return TransactionResolution.COMMIT;
//         }
//         System.out.println("check add user failed");
//         return TransactionResolution.ROLLBACK;
//     }
//
// }
