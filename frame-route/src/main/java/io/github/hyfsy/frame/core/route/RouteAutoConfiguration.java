

package io.github.hyfsy.frame.core.route;

import io.github.hyfsy.frame.core.route.dubbo.config.DubboConfiguration;
import io.github.hyfsy.frame.core.route.job.JobConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.core.route.config.*;
import io.github.hyfsy.frame.core.route.discovery.metadata.DiscoveryMetadataAutoConfiguration;
import io.github.hyfsy.frame.core.route.feign.FeignClientRouteConfiguration;
import io.github.hyfsy.frame.core.route.message.rabbitmq.RabbitMQRouteConfiguration;
import io.github.hyfsy.frame.core.route.message.rocketmq.RocketMQRouteConfiguration;

/**
 * @author hyf
 * @since 1.0.0
 */
@Configuration
@ConditionalOnProperty(value = FrameConstants.PROPERTY_PREFIX + ".route.enabled", matchIfMissing = true)
@EnableConfigurationProperties(RouteProperties.class)
@Import({TransmissionConfiguration.class, WebContextConfiguration.class, GatewayContextConfiguration.class,
    NacosRouteConfiguration.class, RibbonRouteConfiguration.class, LoadBalancerRouteConfiguration.class,
    FeignClientRouteConfiguration.class, RocketMQRouteConfiguration.class, RabbitMQRouteConfiguration.class,
    JobConfiguration.class, DubboConfiguration.class})
@AutoConfigureAfter(DiscoveryMetadataAutoConfiguration.class)
public class RouteAutoConfiguration {

    @Deprecated
    @Bean
    @ConditionalOnMissingBean
    public RouteDataBinder routeDataBinder() {
        return new RouteDataBinder();
    }

    @Bean
    @ConditionalOnMissingBean
    public RouteEnv routeEnv() {
        return new RouteEnv();
    }
}
