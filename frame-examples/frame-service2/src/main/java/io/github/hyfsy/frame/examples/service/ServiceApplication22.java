
package io.github.hyfsy.frame.examples.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8081/send/1
 */
/*
    http://localhost:8085/send/testLossless
    http://192.168.102.67:8089/lossless/offline
    http://192.168.102.67:8081/lossless/goAway
 */
@SpringBootApplication
public class ServiceApplication22 {

    public static void main(String[] args) {
        System.setProperty("server.port", "8089");
        SpringApplication.run(ServiceApplication22.class, args);
    }

}
