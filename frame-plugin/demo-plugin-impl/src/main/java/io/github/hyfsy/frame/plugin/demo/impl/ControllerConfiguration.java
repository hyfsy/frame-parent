
package io.github.hyfsy.frame.plugin.demo.impl;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ControllerConfiguration {

    @Bean
    public Controller1 controller1() {
        return new Controller1();
    }
}
