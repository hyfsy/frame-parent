package io.github.hyfsy.frame.examples.service.test;

import io.github.hyfsy.frame.examples.dubbo.api.DemoService;
import io.github.hyfsy.frame.examples.dubbo.api.Request;
import io.github.hyfsy.frame.examples.dubbo.api.Response;
import org.apache.dubbo.config.annotation.Reference;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

// http://localhost:8081/dubbo/send
@Configuration
@EnableDubbo
public class DubboTests {

    @RestController
    @RequestMapping("/dubbo")
    public static class DubboApi {

        @Reference(registry = "registry-nacos")
        private DemoService demoService;

        @RequestMapping("/send")
        public void send() throws IOException {
            Request request = new Request();
            request.setId(String.valueOf(System.currentTimeMillis()));

            // add breakpoint on NacosRegistry#doSubscribe with condition:  !serviceNames.remove(getLegacySubscribedServiceName(url))
            // 防止consumer订阅旧版service名称，而provider未发布旧版service的服务导致consumer调用应推空保护找不到的问题
            Response response = demoService.invoke(request);
            System.out.println(response);
        }
    }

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

}
