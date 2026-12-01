
package io.github.hyfsy.frame.core.route.spring;

import java.time.Duration;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

/**
 * 兼容低中高版本
 */
public class SpringApplicationRunListenerAdapter implements SpringApplicationRunListener {

    private final SpringApplication springApplication;
    private final String[] args;

    public SpringApplicationRunListenerAdapter(SpringApplication springApplication, String[] args) {
        this.springApplication = springApplication;
        this.args = args;
    }

    // 低版本兼容
    // @Override
    public void started() {}

    @Override
    public void starting() {

    }

    @Override
    public void environmentPrepared(ConfigurableEnvironment environment) {

    }

    @Override
    public void contextPrepared(ConfigurableApplicationContext context) {

    }

    @Override
    public void contextLoaded(ConfigurableApplicationContext context) {

    }

    @Override
    public void started(ConfigurableApplicationContext context) {

    }

    @Override
    public void running(ConfigurableApplicationContext context) {

    }

    @Override
    public void failed(ConfigurableApplicationContext context, Throwable exception) {

    }

    // // 高版本兼容
    // // @Override
    // public void starting(ConfigurableBootstrapContext bootstrapContext) {}
    // public void environmentPrepared(ConfigurableBootstrapContext bootstrapContext,
    // ConfigurableEnvironment environment) {}

    // 高版本兼容
    // @Override
    public void started(ConfigurableApplicationContext context, Duration timeTaken) {
        started(context);
    }

    // 高版本兼容
    // @Override
    public void ready(ConfigurableApplicationContext context, Duration timeTaken) {
        running(context);
    }

    public SpringApplication getSpringApplication() {
        return springApplication;
    }

    public String[] getArgs() {
        return args;
    }
}
