package io.github.hyfsy.frame.examples.service.test;

import io.github.hyfsy.frame.examples.dubbo.api.DemoService;
import io.github.hyfsy.frame.examples.dubbo.api.Request;
import io.github.hyfsy.frame.examples.dubbo.api.Response;
import org.apache.dubbo.config.annotation.Service;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.context.annotation.Configuration;

// http://localhost:8081/dubbo/send
@Configuration
@EnableDubbo
public class DubboTests {

    // @RestController
    // @RequestMapping("/dubbo")
    // public static class DubboApi {
    //
    //     @Reference(registry = "registry-nacos")
    //     private DemoService demoService;
    //
    //     @RequestMapping("/send")
    //     public void send() throws IOException {
    //         Request request = new Request();
    //         request.setId(String.valueOf(System.currentTimeMillis()));
    //
    //         Response response = demoService.invoke(request);
    //         System.out.println(response);
    //     }
    // }

    @Configuration
    public static class DubboConfiguration {

        // @Bean
        // public MongoTemplate<String, Object> mongoTemplate(RedisConnectionFactory redisConnectionFactory) {
        //     RedisTemplate<String, Object> redisTemplate = new RedisTemplat e<>();
        //     redisTemplate.setConnectionFactory(redisConnectionFactory);
        //     redisTemplate.setKeySerializer(RedisSerializer.string());
        //     redisTemplate.setHashKeySerializer(RedisSerializer.string());
        //     redisTemplate.setValueSerializer(RedisSerializer.json());
        //     redisTemplate.setHashValueSerializer(RedisSerializer.json());
        //     return redisTemplate;
        // }
    }

    @Service(registry = "registry-nacos")
    public static class DemoServiceImpl implements DemoService {

        @Override
        public void invoke() {
            System.out.println("invoke");
        }

        @Override
        public Object invoke(String id) {
            System.out.println("invoke: " + id);
            return id;
        }

        @Override
        public Response invoke(Request request) {
            System.out.println(request);
            Response response = new Response();
            response.setId(request.getId());
            response.setTime(System.currentTimeMillis());
            return response;
        }
    }
}
