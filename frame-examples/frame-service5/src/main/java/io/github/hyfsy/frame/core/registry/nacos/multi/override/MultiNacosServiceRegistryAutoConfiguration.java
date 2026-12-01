
package io.github.hyfsy.frame.core.registry.nacos.multi.override;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.client.serviceregistry.AutoServiceRegistrationAutoConfiguration;
import org.springframework.cloud.client.serviceregistry.AutoServiceRegistrationConfiguration;
import org.springframework.cloud.client.serviceregistry.AutoServiceRegistrationProperties;
import org.springframework.context.annotation.Bean;

import com.alibaba.cloud.nacos.ConditionalOnNacosDiscoveryEnabled;
import com.alibaba.cloud.nacos.discovery.NacosDiscoveryAutoConfiguration;
import com.alibaba.cloud.nacos.registry.NacosServiceRegistryAutoConfiguration;
import io.github.hyfsy.frame.core.registry.nacos.multi.MultiNacosDiscoveryProperties;

// @Configuration
@EnableConfigurationProperties
@ConditionalOnNacosDiscoveryEnabled
// @ConditionalOnProperty(value = "spring.cloud.service-registry.auto-registration.enabled", matchIfMissing = true)
// @AutoConfigureAfter({AutoServiceRegistrationConfiguration.class, AutoServiceRegistrationAutoConfiguration.class,
// NacosDiscoveryAutoConfiguration.class})
// @AutoConfigureBefore(NacosServiceRegistryAutoConfiguration.class)
@AutoConfigureBefore({AutoServiceRegistrationConfiguration.class, AutoServiceRegistrationAutoConfiguration.class,
    NacosDiscoveryAutoConfiguration.class, NacosServiceRegistryAutoConfiguration.class})
public class MultiNacosServiceRegistryAutoConfiguration {

    static {
        System.setProperty("spring.cloud.service-registry.auto-registration.enabled", "false");
    }

    // TODO 主server如何处理？

    @Bean
    // @ConditionalOnBean(AutoServiceRegistrationProperties.class)
    public MultiNacosAutoServiceRegistration multiNacosAutoServiceRegistration(
        @Autowired(required = false) AutoServiceRegistrationProperties autoServiceRegistrationProperties,
        MultiNacosDiscoveryProperties properties) {
        return new MultiNacosAutoServiceRegistration(autoServiceRegistrationProperties, properties.getMulti());
    }
}
