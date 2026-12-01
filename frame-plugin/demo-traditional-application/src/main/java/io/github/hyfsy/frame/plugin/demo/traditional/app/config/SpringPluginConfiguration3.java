package io.github.hyfsy.frame.plugin.demo.traditional.app.config;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.plugin.demo.traditional.app.PluginDirWatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.List;

@Configuration
public class SpringPluginConfiguration3 {

    @Configuration
    @ConditionalOnClass(RequestMappingHandlerMapping.class)
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
    public static class ControllerPluginConfiguration3 {

        @Bean
        @ConditionalOnMissingBean
        public PluginDirWatcher pluginDirWatcher() {
            return new PluginDirWatcher();
        }

        @Bean
        @ConditionalOnMissingBean
        public ControllerPluginControl3 controllerPluginControl2(@Autowired(required = false) List<RequestMappingHandlerMapping> requestMappingHandlerMappings) {
            return new ControllerPluginControl3(requestMappingHandlerMappings);
        }
    }
}
