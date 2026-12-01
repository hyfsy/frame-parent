
package io.github.hyfsy.frame.core.route.governance;

import io.github.hyfsy.frame.core.route.governance.config.ConfigListener;
import io.github.hyfsy.frame.core.route.governance.config.ConfigParser;
import io.github.hyfsy.frame.core.route.governance.lossless.LosslessGovernanceConfiguration;
import io.github.hyfsy.frame.core.route.governance.message.MessageGovernanceConfiguration;
import io.github.hyfsy.frame.core.route.governance.removal.RemovalGovernanceConfiguration;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneGovernanceConfiguration;
import io.github.hyfsy.frame.core.route.governance.zone.AvailabilityZoneGovernanceConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.serviceregistry.Registration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.context.annotation.Import;

@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".governance.enabled", matchIfMissing = true)
@EnableConfigurationProperties(GovernanceProperties.class)
public class GovernanceConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public GovernanceConfigRepository governanceConfigRepository(GovernanceProperties governanceProperties,
                                                                 ConfigListener configListener, ConfigParser configParser) {
        return new DefaultGovernanceConfigRepository(governanceProperties, configListener, configParser);
    }

    @Bean
    @ConditionalOnMissingBean
    public ServerPredicateManager serverPredicateManager() {
        return new ServerPredicateManager();
    }

    // TODO 这个条件暂时加这里，以后优化
    @ConditionalOnClass(Registration.class)
    @ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".governance.enabled", matchIfMissing = true)
    @Import(value = {SwimmingLaneGovernanceConfiguration.class, MessageGovernanceConfiguration.class,
            AvailabilityZoneGovernanceConfiguration.class, LosslessGovernanceConfiguration.class,
            RemovalGovernanceConfiguration.class})
    public static class GovernanceAutoConfiguration {

    }
}
