
package io.github.hyfsy.frame.core.route.governance.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.nacos.NacosConfigManager;
import io.github.hyfsy.frame.core.route.nacos.NacosConfigGovernanceProperties;
import io.github.hyfsy.frame.core.route.nacos.NacosConfigListener;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class GovernanceConfigConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ConfigListener configListener() {
        return new LocalFileConfigListener();
    }

    @Configuration
    @ConditionalOnClass(ObjectMapper.class)
    public static class JacksonConfigConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public ConfigParser configParser(@Autowired(required = false) ObjectMapper objectMapper) {
            if (objectMapper == null) {
                return new JacksonConfigParser();
            } else {
                // objectMapper
                return new JacksonConfigParser();
            }
        }
    }

    @Configuration
    @ConditionalOnClass(NacosConfigManager.class)
    @EnableConfigurationProperties(NacosConfigGovernanceProperties.class)
    public static class NacosConfigConfiguration {
        @Bean
        @ConditionalOnMissingBean
        public ConfigListener configListener(NacosConfigManager nacosConfigManager,
            NacosConfigGovernanceProperties nacosConfigGovernanceProperties) {
            return new NacosConfigListener(nacosConfigManager, nacosConfigGovernanceProperties);
        }
    }

}
