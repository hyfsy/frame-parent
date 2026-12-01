
package io.github.hyfsy.frame.examples.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8081/send/1
 */
@SpringBootApplication
public class ServiceApplication2 {

    public static void main(String[] args) {
        SpringApplication.run(ServiceApplication2.class, args);
    }

}
