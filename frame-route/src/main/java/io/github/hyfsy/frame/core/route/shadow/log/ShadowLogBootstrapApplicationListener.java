
package io.github.hyfsy.frame.core.route.shadow.log;

import io.github.hyfsy.frame.core.route.spring.SpringApplicationRunListenerAdapter;
import org.springframework.boot.SpringApplication;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;

public class ShadowLogBootstrapApplicationListener
    extends SpringApplicationRunListenerAdapter implements Ordered {

    public static final String BOOTSTRAP_PROPERTY_SOURCE_NAME = "bootstrap";

    public ShadowLogBootstrapApplicationListener(SpringApplication springApplication, String[] args) {
        super(springApplication, args);
    }

    @Override
    public void environmentPrepared(ConfigurableEnvironment environment) {
        if (!environment.getProperty("spring.cloud.bootstrap.enabled", Boolean.class,
                true)) {
            return;
        }
        // don't listen to events in a bootstrap context
        if (environment.getPropertySources().contains(BOOTSTRAP_PROPERTY_SOURCE_NAME)) {
            return;
        }
        getSpringApplication().addInitializers(new ShadowLogApplicationContextInitializer());
    }

    @Override
    public int getOrder() {
        // after EventPublishingRunListener
        return 1;
    }

}