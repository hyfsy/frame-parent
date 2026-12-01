
package io.github.hyfsy.frame.plugin.demo.traditional.app;

import io.github.hyfsy.frame.plugin.spring.SpringPluginConfiguration2;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(exclude = SpringPluginConfiguration2.class)
public class PluginLocalApplication {

    public static void main(String[] args) {
        SpringApplication.run(PluginLocalApplication.class, args);
    }

}
