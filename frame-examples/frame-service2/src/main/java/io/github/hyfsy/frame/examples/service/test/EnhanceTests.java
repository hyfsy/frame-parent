package io.github.hyfsy.frame.examples.service.test;

import io.github.hyfsy.frame.common.enhance.Enhance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
public class EnhanceTests {

    @Bean
    public Enhance enhance() {
        return new Enhance();
    }

    @Bean
    public List<Enhance> enhances() {
        return Arrays.asList(new Enhance());
    }
}
