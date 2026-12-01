
package io.github.hyfsy.frame.core.route.governance.zone;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import io.github.hyfsy.frame.core.route.governance.GovernanceConfigRepository;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

@Configuration
public class AvailabilityZoneGovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public AvailabilityZoneManager availabilityZoneManager(GovernanceConfigRepository governanceConfigRepository,
        ServiceMetadata serviceMetadata) {
        return new AvailabilityZoneManager(governanceConfigRepository, serviceMetadata);
    }

    @Order(-1000) // 较高优先级
    @Bean
    @ConditionalOnMissingBean
    public AvailabilityZoneServerPredicate
        availabilityZoneServerPredicate(AvailabilityZoneManager availabilityZoneManager) {
        return new AvailabilityZoneServerPredicate(availabilityZoneManager);
    }
}
