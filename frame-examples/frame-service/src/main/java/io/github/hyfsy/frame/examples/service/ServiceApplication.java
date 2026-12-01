
package io.github.hyfsy.frame.examples.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8080/send/1
 */
@SpringBootApplication
@EnableFeignClients("io.github.hyfsy.frame.examples.service.feign")
public class ServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication.class, args);
    }

}
