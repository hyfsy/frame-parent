
package io.github.hyfsy.frame.swh;

import javax.servlet.http.HttpServletRequest;

import io.github.hyfsy.frame.core.route.ServiceMetadata;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.nacos.NacosConfigManager;
import io.github.hyfsy.frame.common.annotation.SpringApplicationName;

@Configuration
@ConditionalOnClass(NacosConfigManager.class)
@EnableConfigurationProperties(CompatibleSwitchProperties.class)
public class CompatibleSwitchConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public SwitchCompatible switchCompatible() {
        return new SwitchCompatible();
    }

    @Bean
    @ConditionalOnMissingBean
    public TagProvider tagProvider() {
        return new NacosPropertiesTagProvider();
    }

    @Configuration
    @ConditionalOnClass(ServiceMetadata.class)
    public static class RouteTagProviderConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public TagProvider tagProvider(ServiceMetadata serviceMetadata) {
            return new ServiceMetadataTagProvider(serviceMetadata);
        }
    }

    @Bean
    @ConditionalOnMissingBean
    public SwitchConfigInitializer switchConfigInitializer(NacosConfigManager nacosConfigManager,
        @SpringApplicationName String appName, TagProvider tagProvider, CompatibleSwitchProperties properties) {
        return new SwitchConfigInitializer(
            nacosConfigManager.getNacosConfigProperties().assembleConfigServiceProperties(), appName, tagProvider,
            properties);
    }

    @Configuration
    @ConditionalOnClass(HttpServletRequest.class)
    public static class SwitchControllerConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public SwitchController switchController() {
            return new SwitchController();
        }
    }
}
