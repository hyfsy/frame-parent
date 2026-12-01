
package io.github.hyfsy.frame.core.route.governance.lossless.readiness;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// TODO /health
@Configuration
public class LosslessReadinessConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LosslessReadinessService losslessReadinessService() {
        return new LosslessReadinessService();
    }

    @Bean
    @ConditionalOnMissingBean
    public ReadinessStateMaintainer readinessDetector(LosslessReadinessService losslessReadinessService) {
        return new ReadinessStateMaintainer(losslessReadinessService);
    }

}
