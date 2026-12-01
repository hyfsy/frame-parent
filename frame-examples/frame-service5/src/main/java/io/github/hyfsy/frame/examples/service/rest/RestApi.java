
package io.github.hyfsy.frame.examples.service.rest;

import java.util.Arrays;
import java.util.List;

import javax.annotation.Resource;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import io.github.hyfsy.frame.core.route.TransmissionProvider;

@RestController
@RequestMapping("/rest")
public class RestApi {

    @Configuration
    public static class RestTemplateConfig {

        @Bean
        public RestTemplate restTemplate(RestTemplateBuilder builder) {
            return builder.build();
        }

        @Bean
        public TransmissionProvider testTransmissionProvider() {
            return new TransmissionProvider() {
                @Override
                public List<String> getTransmissionParameters() {
                    return Arrays.asList("ttt");
                }
            };
        }
    }

    @Resource
    private RestTemplate restTemplate;

    @RequestMapping("/get")
    public void get() {
        ResponseEntity<String> forEntity = restTemplate.getForEntity("https://www.baidu.com?ttt=2", String.class);
        System.out.println(forEntity.getStatusCodeValue());
    }

}
