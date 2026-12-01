
package io.github.hyfsy.frame.examples.service3;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * curl -H X-R-D:{\"tag\":\"hyf\"} http://localhost:8085/send/1
 * <p>
 * -javaagent:C:\\Users\\user\\oneagent\\core\\oneagent@0.0.2-SNAPSHOT\\one-java-agent.jar
 */
@SpringBootApplication
public class ServiceApplication3 {

    public static void main(String[] args) throws Exception {
        SpringApplication.run(ServiceApplication3.class, args);
    }

}
