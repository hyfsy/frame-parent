// package io.github.hyfsy.frame.examples.service.test;
//
// import com.alibaba.fastjson.JSON;
// import io.github.hyfsy.frame.message.MQClient;
// import io.github.hyfsy.frame.message.listener.MessageListener;
// import io.github.hyfsy.frame.message.rabbitmq.util.Topology;
// import lombok.Data;
// import lombok.experimental.Accessors;
// import org.springframework.amqp.core.Declarables;
// import org.springframework.amqp.core.Exchange;
// import org.springframework.amqp.core.Message;
// import org.springframework.amqp.core.MessageProperties;
// import org.springframework.amqp.rabbit.annotation.RabbitListener;
// import org.springframework.amqp.rabbit.core.RabbitTemplate;
// import org.springframework.context.annotation.Bean;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
//
// @Configuration
// public class RabbitTests {
//
//     @RestController
//     @RequestMapping("/rabbit")
//     public static class RabbitApi {
//         @Resource
//         private RabbitTemplate rabbitTemplate;
//         @Resource
//         private MQClient mqClient;
//         @RequestMapping("/send")
//         public void send() {
//             String json = JSON.toJSONString(new Response().setId(1L));
//             // rabbitTemplate.send("test.shadow", "test.shadow.queue", new Message(json.getBytes(), new MessageProperties()));
//             // rabbitTemplate.send("test.shadow", "test.shadow.queue2", new Message(json.getBytes(), new MessageProperties()));
//             Response response = new Response().setId(System.currentTimeMillis());
//             mqClient.send("test.shadow.queue", response);
//             mqClient.send("test.shadow.queue2", response);
//         }
//
//         @Data
//         @Accessors(chain = true)
//         public static class Response {
//             private Long id;
//         }
//     }
//
//     @Configuration
//     public static class RabbitConfiguration {
//
//         @Bean
//         public Declarables declarables(Exchange rootExchange) {
//             return new Declarables(Topology.create(rootExchange)
//                     .linkTopicExchange("test.shadow", e -> {
//                         e.linkQueue("test.shadow.queue")
//                                 .linkQueue("test.shadow.queue2");
//                     }).link());
//         }
//
//         @RabbitListener(queues = "test.shadow.queue")
//         public void listenTest(Message message) {
//             String json = new String(message.getBody());
//             System.out.println(json);
//         }
//
//         @MessageListener(type = "test.shadow.queue2")
//         public void listenTest2(io.github.hyfsy.frame.message.Message message) {
//             System.out.println(message.getPayload());
//             // String json = new String(message.getBody());
//             // System.out.println(json);
//         }
//
//         // @Bean
//         // public RabbitTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
//         //     RedisTemplate<String, Object> redisTemplate = new RedisTemplat e<>();
//         //     redisTemplate.setConnectionFactory(redisConnectionFactory);
//         //     redisTemplate.setKeySerializer(RedisSerializer.string());
//         //     redisTemplate.setHashKeySerializer(RedisSerializer.string());
//         //     redisTemplate.setValueSerializer(RedisSerializer.json());
//         //     redisTemplate.setHashValueSerializer(RedisSerializer.json());
//         //     return redisTemplate;
//         // }
//     }
// }
