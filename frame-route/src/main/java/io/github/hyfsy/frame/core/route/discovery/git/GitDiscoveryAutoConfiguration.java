

package io.github.hyfsy.frame.core.route.discovery.git;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author hyf
 * @since 1.0.0
 */
@Configuration
public class GitDiscoveryAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".discovery.git.enabled", matchIfMissing = true)
    public GitDiscoveryMetadataAware gitDiscoveryMetadataAware() {
        return new GitDiscoveryMetadataAware();
    }
}
