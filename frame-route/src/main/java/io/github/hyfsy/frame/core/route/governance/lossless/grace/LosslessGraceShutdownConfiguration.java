
package io.github.hyfsy.frame.core.route.governance.lossless.grace;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LosslessGraceShutdownConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GraceShutdownService graceShutdownService() {
        return new GraceShutdownService();
    }

    // TODO WS Configuration

}
