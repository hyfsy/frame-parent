
package io.github.hyfsy.frame.examples.service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8082/send/1
 * <p>
 * -javaagent:C:\\Users\\user\\oneagent\\core\\oneagent@0.0.2-SNAPSHOT\\one-java-agent.jar
 */
@SpringBootApplication
public class ServiceApplicationWar extends SpringBootServletInitializer {

    public static void main(String[] args) {
        System.out.println("------------------------- main =----------------------");
        System.out.println("------------------------- main =----------------------");
        System.out.println("------------------------- main =----------------------");
        System.out.println("------------------------- main =----------------------");
        System.out.println("------------------------- main =----------------------");
        System.out.println("------------------------- main =----------------------");
        SpringApplication.run(ServiceApplicationWar.class, args);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
        return builder.sources(ServiceApplicationWar.class);
    }
}
