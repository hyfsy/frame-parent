
package io.github.hyfsy.frame.examples.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class AppRun implements ApplicationRunner {
    @Override
    public void run(ApplicationArguments args) throws Exception {
        ClassLoader cl = getClass().getClassLoader();
        System.out.println("AppRun cl: " + cl);
        System.out.println();
        System.out.println("AppRun cl name: " + cl.getClass().getName());
    }
}
