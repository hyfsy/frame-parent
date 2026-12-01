// package io.github.hyfsy.frame.examples.service.test;
//
// import lombok.Data;
// import org.apache.dubbo.config.annotation.Reference;
// import org.apache.dubbo.config.annotation.Service;
// import org.apache.dubbo.config.spring.context.annotation.DubboComponentScan;
// import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
// import org.springframework.context.annotation.Configuration;
// import org.springframework.web.bind.annotation.RequestMapping;
// import org.springframework.web.bind.annotation.RestController;
//
// import javax.annotation.Resource;
// import java.io.ByteArrayInputStream;
// import java.io.IOException;
// import java.util.List;
//
// // http://localhost:8081/dubbo/send
// @Configuration
// @EnableDubbo
// public class DubboTests {
//
//     @RestController
//     @RequestMapping("/dubbo")
//     public static class DubboApi {
//
//         @Reference(registry = "registry-nacos")
//         private DemoService demoService;
//
//         @RequestMapping("/send")
//         public void send() throws IOException {
//             Request request = new Request();
//             request.setId(String.valueOf(System.currentTimeMillis()));
//
//             Response response = demoService.invoke(request);
//             System.out.println(response);
//         }
//     }
//
//     @Configuration
//     public static class DubboConfiguration {
//
//         // @Bean
//         // public MongoTemplate<String, Object> mongoTemplate(RedisConnectionFactory redisConnectionFactory) {
//         //     RedisTemplate<String, Object> redisTemplate = new RedisTemplat e<>();
//         //     redisTemplate.setConnectionFactory(redisConnectionFactory);
//         //     redisTemplate.setKeySerializer(RedisSerializer.string());
//         //     redisTemplate.setHashKeySerializer(RedisSerializer.string());
//         //     redisTemplate.setValueSerializer(RedisSerializer.json());
//         //     redisTemplate.setHashValueSerializer(RedisSerializer.json());
//         //     return redisTemplate;
//         // }
//     }
//
//     @Data
//     public static class Response {
//         private String id;
//         private Long time;
//     }
//
//     @Data
//     public static class Request {
//         private String id;
//     }
//
//     public static interface DemoService {
//         void invoke();
//         Object invoke(String id);
//         Response invoke(Request request);
//     }
//
//     @Service(registry = "registry-nacos")
//     public static class DemoServiceImpl implements DemoService {
//
//         @Override
//         public void invoke() {
//             System.out.println("invoke");
//         }
//
//         @Override
//         public Object invoke(String id) {
//             System.out.println("invoke: " + id);
//             return id;
//         }
//
//         @Override
//         public Response invoke(Request request) {
//             System.out.println(request);
//             Response response = new Response();
//             response.setId(request.getId());
//             response.setTime(System.currentTimeMillis());
//             return response;
//         }
//     }
// }
