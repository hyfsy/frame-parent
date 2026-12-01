
package io.github.hyfsy.frame.core.registry.nacos.multi;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.nacos.ConditionalOnNacosDiscoveryEnabled;
import com.alibaba.cloud.nacos.NacosDiscoveryProperties;
import com.alibaba.cloud.nacos.discovery.NacosDiscoveryAutoConfiguration;

@Configuration
@ConditionalOnNacosDiscoveryEnabled
@AutoConfigureBefore(NacosDiscoveryAutoConfiguration.class)
public class MultiNacosAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public NacosDiscoveryProperties nacosProperties() {
        return new MultiNacosDiscoveryProperties();
    }

    // TODO client分离

}
