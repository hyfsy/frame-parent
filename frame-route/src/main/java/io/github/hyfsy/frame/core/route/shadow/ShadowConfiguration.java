package io.github.hyfsy.frame.core.route.shadow;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.shadow.baffle.BaffleConfiguration;
import io.github.hyfsy.frame.core.route.shadow.cache.CacheShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.database.config.DataSourceShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.job.JobShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.log.LogShadowConfiguration;
import io.github.hyfsy.frame.core.route.shadow.mq.MQShadowConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Import;

@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".shadow.enabled", havingValue = "true")
@EnableConfigurationProperties(ShadowProperties.class)
@Import({LogShadowConfiguration.class, DataSourceShadowConfiguration.class, MQShadowConfiguration.class,
        CacheShadowConfiguration.class, JobShadowConfiguration.class, BaffleConfiguration.class})
public class ShadowConfiguration {
}
