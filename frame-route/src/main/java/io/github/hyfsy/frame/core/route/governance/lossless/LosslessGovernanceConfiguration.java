
package io.github.hyfsy.frame.core.route.governance.lossless;

import io.github.hyfsy.frame.core.route.governance.lossless.readiness.LosslessReadinessConfiguration;
import io.github.hyfsy.frame.core.route.governance.lossless.warmup.LosslessWarmupConfiguration;
import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.core.route.governance.lossless.delay.LosslessDelayConfiguration;
import io.github.hyfsy.frame.core.route.governance.lossless.grace.LosslessGraceShutdownConfiguration;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeConfiguration;

@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".governance.lossless.enabled", havingValue = "true",
    matchIfMissing = true)
@Import(value = {LosslessDelayConfiguration.class, LosslessWarmupConfiguration.class, LosslessNoticeConfiguration.class,
    LosslessGraceShutdownConfiguration.class, LosslessReadinessConfiguration.class})
public class LosslessGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LosslessContext losslessContext() {
        return new LosslessContext();
    }

    @Bean
    @ConditionalOnMissingBean
    public LosslessConfig losslessConfig(@SpringApplicationName String appName,
        GovernanceConfigRepository governanceConfigRepository) {
        return new LosslessConfigProxy(appName, governanceConfigRepository);
    }

    @Bean
    @ConditionalOnMissingBean
    public LosslessEndpoint losslessEndpoint() {
        return new LosslessEndpoint();
    }

}
