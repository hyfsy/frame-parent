
package io.github.hyfsy.frame.core.route.governance.lossless.delay;

import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessConfig;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cloud.client.serviceregistry.AbstractAutoServiceRegistration;

/**
 * 防止 AbstractAutoServiceRegistration 急切初始化，没有被自动代理的情况
 */
public class AutoServiceRegistrationEagerInitializeChecker implements BeanPostProcessor, ApplicationRunner {

    @Autowired
    private ObjectProvider<LosslessConfig> losslessConfigObjectProvider;

    private boolean eager = true;

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof AbstractAutoServiceRegistration) {
            eager = false;
        }

        return bean;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        LosslessConfig losslessConfig = losslessConfigObjectProvider.getIfAvailable();
        if (eager && losslessConfig != null && losslessConfig.isEnabled() && losslessConfig.getDelayTime() > 0) {
            // throw new IllegalStateException("AutoServiceRegistration has been eager initialized");
            Loggers.ROUTE.warn("AutoServiceRegistration has been eager initialized, delay register is disabled",
                new IllegalStateException());
        }
    }
}
