

package io.github.hyfsy.frame.core.route.discovery;

import io.github.hyfsy.frame.core.route.discovery.client.DiscoveryClientAutoConfiguration;
import io.github.hyfsy.frame.core.route.discovery.metadata.DiscoveryMetadataAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * @author hyf
 * @since 1.0.0
 */
@Configuration
@Import({DiscoveryMetadataAutoConfiguration.class, DiscoveryClientAutoConfiguration.class})
public class DiscoveryAutoConfiguration {}
