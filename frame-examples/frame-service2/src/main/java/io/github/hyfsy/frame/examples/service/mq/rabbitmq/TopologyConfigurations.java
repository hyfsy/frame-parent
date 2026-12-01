//
// package io.github.hyfsy.frame.examples.service.mq.rabbitmq;
//
// import javax.annotation.Resource;
//
// import org.springframework.amqp.core.*;
// import org.springframework.context.annotation.*;
// import org.springframework.core.type.AnnotatedTypeMetadata;
// import org.springframework.core.type.AnnotationMetadata;
// import org.springframework.web.bind.annotation.GetMapping;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RequestParam;
// import org.springframework.web.bind.annotation.RestController;
//
// import io.github.hyfsy.frame.examples.service.mq.Payload;
// import io.github.hyfsy.frame.message.MQClient;
// import io.github.hyfsy.frame.message.listener.MessageListener;
//
// @Configuration
// public class TopologyConfigurations {
//
//     // @Configuration
//     public static class TopologyConfiguration {
//
//         // 低版本用 List<Declarable>
//         @Bean
//         public Declarables declarables_topology(Exchange rootExchange) {
//
//             Queue q1 = new Queue("q1");
//             Binding b1 = BindingBuilder.bind(q1).to(rootExchange).with(q1.getName()).noargs();
//
//             Exchange e2 = new TopicExchange("e2.#");
//             Binding b2 = BindingBuilder.bind(e2).to(rootExchange).with(e2.getName()).noargs();
//
//             Exchange e3 = new TopicExchange("e3.#");
//             Queue q3 = new Queue("e3.q3");
//             Binding b3_1 = BindingBuilder.bind(e3).to(rootExchange).with(e3.getName()).noargs();
//             Binding b3_2 = BindingBuilder.bind(q3).to(e3).with(q3.getName()).noargs();
//
//             Exchange e4_1 = new TopicExchange("e4_1.#");
//             Exchange e4_2 = new TopicExchange("e4_1.e4_2.#");
//             Binding b4_1 = BindingBuilder.bind(e4_1).to(rootExchange).with(e4_1.getName()).noargs();
//             Binding b4_2 = BindingBuilder.bind(e4_2).to(e4_1).with(e4_2.getName()).noargs();
//
//             Exchange e5_1 = new TopicExchange("e5_1.#");
//             Exchange e5_2 = new TopicExchange("e5_1.e5_2.#");
//             Queue q5 = new Queue("e5_1.e5_2.q5");
//             Binding b5_1 = BindingBuilder.bind(e5_1).to(rootExchange).with(e5_1.getName()).noargs();
//             Binding b5_2 = BindingBuilder.bind(e5_2).to(e5_1).with(e5_2.getName()).noargs();
//             Binding b5_3 = BindingBuilder.bind(q5).to(e5_2).with(q5.getName()).noargs();
//
//             return new Declarables(q1, b1, e2, b2, e3, q3, b3_1, b3_2, e4_1, e4_2, b4_1, b4_2, e5_1, e5_2, q5, b5_1,
//                 b5_2, b5_3);
//         }
//     }
//
//     @Conditional(TopologyCondition.class)
//     @Configuration
//     public static class TopologyConfiguration_work {
//         // 工作模式
//         @Bean
//         public Declarables declarables_work(Exchange rootExchange) {
//             Queue q1 = new Queue("q1"); // 不推荐此模式
//             Binding b1 = BindingBuilder.bind(q1).to(rootExchange).with(q1.getName()).noargs();
//             return new Declarables(q1, b1);
//         }
//
//         @MessageListener(type = "q1")
//         public void handle(String message) {
//             System.out.println("work receive message: " + message);
//         }
//     }
//
//     @Conditional(TopologyCondition.class)
//     @Configuration
//     public static class TopologyConfiguration_publish_subscribe {
//         // 发布订阅模式
//         @Bean
//         public Declarables declarables_publish_subscribe(Exchange rootExchange) {
//             Exchange e1 = new FanoutExchange("e1.#");
//             Queue q1 = new Queue("e1.q1"); // 队列推荐消费者端自行指定，队列的routingKey无需指定
//             Queue q2 = new Queue("e1.q2");
//             Binding b1 = BindingBuilder.bind(e1).to(rootExchange).with(e1.getName()).noargs();
//             Binding b2 = BindingBuilder.bind(q1).to(e1).with("").noargs();
//             Binding b3 = BindingBuilder.bind(q2).to(e1).with("").noargs();
//             return new Declarables(e1, q1, q2, b1, b2, b3);
//         }
//
//         @MessageListener(type = "e1.q1")
//         public void handle1(String message) {
//             System.out.println("publish_subscribe1 receive message: " + message);
//         }
//
//         @MessageListener(type = "e1.q2")
//         public void handle2(String message) {
//             System.out.println("publish_subscribe2 receive message: " + message);
//         }
//     }
//
//     @Conditional(TopologyCondition.class)
//     @Configuration
//     public static class TopologyConfiguration_routing {
//         // 路由模式
//         @Bean
//         public Declarables declarables_routing(Exchange rootExchange) {
//             Exchange e1 = new DirectExchange("e1.#");
//             Queue q1 = new Queue("e1.q1"); // 队列推荐消费者端自行指定，队列的routingKey要有交换机前缀
//             Queue q2 = new Queue("e1.q2");
//             Binding b1 = BindingBuilder.bind(e1).to(rootExchange).with(e1.getName()).noargs();
//             Binding b2 = BindingBuilder.bind(q1).to(e1).with(q1.getName()).noargs();
//             Binding b3 = BindingBuilder.bind(q2).to(e1).with(q2.getName()).noargs();
//             return new Declarables(e1, q1, q2, b1, b2, b3);
//         }
//
//         @MessageListener(type = "e1.q1")
//         public void handle1(String message) {
//             System.out.println("routing1 receive message: " + message);
//         }
//
//         @MessageListener(type = "e1.q2")
//         public void handle2(String message) {
//             System.out.println("routing2 receive message: " + message);
//         }
//     }
//
//     @Conditional(TopologyCondition.class)
//     @Configuration
//     public static class TopologyConfiguration_topic {
//         // 主题模式
//         @Bean
//         public Declarables declarables_topic(Exchange rootExchange) {
//             Exchange e1 = new TopicExchange("e1.#");
//             Queue q1 = new Queue("e1.t1.q1"); // 队列推荐消费者端自行指定，队列的routingKey要有交换机前缀
//             Queue q2 = new Queue("e1.q2.t1.t2.t3");
//             Binding b1 = BindingBuilder.bind(e1).to(rootExchange).with(e1.getName()).noargs();
//             Binding b2 = BindingBuilder.bind(q1).to(e1).with("e1.#.q1").noargs();
//             Binding b3 = BindingBuilder.bind(q2).to(e1).with("e1.q2.#").noargs();
//             return new Declarables(e1, q1, q2, b1, b2, b3);
//         }
//
//         @MessageListener(type = "e1.t1.q1")
//         public void handle1(String message) {
//             System.out.println("topic1 receive message: " + message);
//         }
//
//         @MessageListener(type = "e1.q2.t1.t2.t3")
//         public void handle2(String message) {
//             System.out.println("topic2 receive message: " + message);
//         }
//     }
//
//     public static class TopologyCondition implements Condition {
//
//         @Override
//         public boolean matches(ConditionContext context, AnnotatedTypeMetadata metadata) {
//             if (metadata instanceof AnnotationMetadata) {
//                 AnnotationMetadata annotationMetadata = (AnnotationMetadata)metadata;
//                 return annotationMetadata.getClassName().endsWith(TOPOLOGY_TYPE_VALUE);
//             }
//             return false;
//         }
//     }
//
//     public static final String TOPOLOGY_TYPE_NONE = "NONE";
//     public static final String TOPOLOGY_TYPE_WORK = "TopologyConfiguration_work"; // q1
//     public static final String TOPOLOGY_TYPE_PUBLISH_SUBSCRIBE = "TopologyConfiguration_publish_subscribe"; // e1.q1
//                                                                                                             // e1.q2
//     public static final String TOPOLOGY_TYPE_ROUTING = "TopologyConfiguration_routing"; // e1.q1 e1.q2
//     public static final String TOPOLOGY_TYPE_TOPIC = "TopologyConfiguration_topic"; // e1.t1.q1 e1.q2.t1.t2.t3
//     public static final String TOPOLOGY_TYPE_VALUE = TOPOLOGY_TYPE_NONE;
//
//     @RestController
//     @RequestMapping("/topology/send")
//     public static class SendMessageApi {
//         @Resource
//         private MQClient mqClient;
//
//         // http://localhost:8081/topology/send?type=q1
//         @GetMapping(params = "type")
//         public void send(@RequestParam("type") String type) {
//             mqClient.send(type, new Payload.Msg1());
//         }
//     }
// }