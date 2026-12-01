
package io.github.hyfsy.frame.plugin.spring;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import io.github.hyfsy.frame.plugin.config.PluginConfiguration;
import io.github.hyfsy.frame.plugin.spring.controller.ControllerPluginControl2;
import io.github.hyfsy.frame.plugin.spring.controller.RequestMappingRefresher2;

/**
 * spring容器不隔离型，配合 {@link SpringPluginSupport}
 */
@Configuration
@AutoConfigureBefore(PluginConfiguration.class)
@ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
public class SpringPluginConfiguration2 {

    @Configuration
    @ConditionalOnClass(RequestMappingHandlerMapping.class)
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
    public static class ControllerPluginConfiguration2 {

        @Bean
        @ConditionalOnMissingBean
        public RequestMappingRefresher2 requestMappingRefresher2() {
            return new RequestMappingRefresher2();
        }

        @Bean
        @ConditionalOnMissingBean
        public ControllerPluginControl2 controllerPluginControl2(RequestMappingRefresher2 requestMappingRefresher2) {
            return new ControllerPluginControl2(requestMappingRefresher2);
        }
    }
}
