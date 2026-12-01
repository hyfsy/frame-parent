
package io.github.hyfsy.frame.init;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;

public class SystemLoadLogListener implements SpringApplicationRunListener {

    private static final Log LOG = LogFactory.getLog(SystemLoadLogListener.class);

    private final String name;
    private long start;

    public SystemLoadLogListener(SpringApplication application, String[] args) {
        this.name = application.getMainApplicationClass().getSimpleName();
    }

    @Override
    public void starting() {
        start = System.currentTimeMillis();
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
        LOG.info(name + " load time: " + (System.currentTimeMillis() - start));
    }

    @Override
    public void failed(ConfigurableApplicationContext context, Throwable exception) {

    }
}
