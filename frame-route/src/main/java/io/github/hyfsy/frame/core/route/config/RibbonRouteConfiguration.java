
package io.github.hyfsy.frame.core.route.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.netflix.ribbon.RibbonClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.hyfsy.frame.core.route.ribbon.DefaultRibbonServerWrapper;
import io.github.hyfsy.frame.core.route.ribbon.RibbonClientRouteConfiguration;
import io.github.hyfsy.frame.core.route.ribbon.RibbonServerWrapper;
import com.netflix.loadbalancer.Server;

@Configuration
@ConditionalOnProperty(value = "spring.cloud.loadbalancer.ribbon.enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnClass(Server.class)
@RibbonClients(defaultConfiguration = RibbonClientRouteConfiguration.class)
public class RibbonRouteConfiguration {

    @Bean
    @ConditionalOnMissingBean(RibbonServerWrapper.class)
    public DefaultRibbonServerWrapper defaultRibbonServerWrapper() {
        return new DefaultRibbonServerWrapper();
    }

}
