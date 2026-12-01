
package io.github.hyfsy.frame.core.route.governance.lossless.readiness;

import java.time.Duration;

import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.Ordered;

import io.github.hyfsy.frame.core.route.spring.SpringApplicationRunListenerAdapter;

public class ReadinessStateSwitcher extends SpringApplicationRunListenerAdapter implements Ordered {

    public ReadinessStateSwitcher(SpringApplication springApplication, String[] args) {
        super(springApplication, args);
    }

    @Override
    public int getOrder() {
        // after EventPublishingRunListener
        return 1;
    }

    // 低版本不会触发，高版本自动触发
    @Override
    public void ready(ConfigurableApplicationContext context, Duration timeTaken) {
        ReadinessStateMaintainer readinessStateMaintainer = context.getBean(ReadinessStateMaintainer.class);
        boolean ready = readinessStateMaintainer.ready();
        if (!ready) {
            // 重置默认的状态
            readinessStateMaintainer.switchRefusingTraffic(context);
        }
    }
}
