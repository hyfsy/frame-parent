
package io.github.hyfsy.frame.core.route.config;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.nacos.ribbon.NacosServer;
import io.github.hyfsy.frame.core.route.nacos.NacosRibbonServerWrapper;
import io.github.hyfsy.frame.core.route.ribbon.RibbonServerWrapper;
import com.netflix.loadbalancer.Server;

@Configuration
@ConditionalOnClass({Server.class, NacosServer.class})
@AutoConfigureBefore(RibbonRouteConfiguration.class)
public class NacosRouteConfiguration {

    @Bean
    @ConditionalOnMissingBean(RibbonServerWrapper.class)
    public NacosRibbonServerWrapper nacosRibbonServerWrapper() {
        return new NacosRibbonServerWrapper();
    }
}
