// package io.github.hyfsy.frame.examples.service.test;
//
// import lombok.Data;
// import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
// import org.apache.rocketmq.spring.core.RocketMQListener;
// import org.apache.rocketmq.spring.core.RocketMQTemplate;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.messaging.support.MessageBuilder;
// import org.springframework.stereotype.Component;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
//
// @Configuration
// public class RocketTests {
//
//     @RestController
//     @RequestMapping("/rocket")
//     public static class RocketApi {
//         @Resource
//         private RocketMQTemplate rocketMQTemplate;
//         @RequestMapping("/send")
//         public void send() {
//             Response response = new Response();
//             response.setId(System.currentTimeMillis());
//             rocketMQTemplate.send("test_shadow", MessageBuilder.withPayload(response).build());
//         }
//
//         @Data
//         public static class Response {
//             private Long id;
//         }
//     }
//
//     @Component
//     @RocketMQMessageListener(consumerGroup = "${spring.application.name}", topic = "test_shadow")
//     public static class Listener implements RocketMQListener<RocketApi.Response> {
//         @Override
//         public void onMessage(RocketApi.Response message) {
//             System.out.println(message);
//         }
//     }
//
//     @Configuration
//     public static class RocketConfiguration {
//
//         // @Bean
//         // public RocketTemplate<String, Object> redisTemplate(RedisConnectionFactory redisConnectionFactory) {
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
