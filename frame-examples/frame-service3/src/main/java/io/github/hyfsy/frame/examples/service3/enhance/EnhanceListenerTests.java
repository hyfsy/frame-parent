package io.github.hyfsy.frame.examples.service3.enhance;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.HashSet;

@Configuration
public class EnhanceListenerTests {

    @Bean
    public CheckDependenciesEnhanceListener checkDependenciesEnhanceListener() {
        CheckDependenciesEnhanceListener listener = new CheckDependenciesEnhanceListener();
        listener.setThrowException(false);
        listener.setSupportedPackage(new HashSet<>(Arrays.asList("org")));
        // listener.setSkippedPackage(new HashSet<>(Arrays.asList("org.redisson.api")));
        return listener;
    }
}
