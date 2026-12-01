package io.github.hyfsy.frame.core.route.mock;

import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MockConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public MockConfigsProxy mockConfigsProxy(@SpringApplicationName String appName,
                                                       GovernanceConfigRepository governanceConfigRepository) {
        return new MockConfigsProxy(appName, governanceConfigRepository);
    }

    @Bean
    @ConditionalOnMissingBean
    public MockConfigRefresher mockConfigRefresher() {
        return new MockConfigRefresher();
    }
}
