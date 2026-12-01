
package io.github.hyfsy.frame.core.route.governance.lossless.warmup;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class LosslessWarmupConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LosslessWarmupService losslessWarmupService() {
        return new LosslessWarmupService();
    }

    @Order(2000)
    @Bean
    @ConditionalOnMissingBean
    public WarmupServerPredicate losslessServerPredicate(LosslessWarmupService losslessWarmupService) {
        return new WarmupServerPredicate(losslessWarmupService);
    }
}
