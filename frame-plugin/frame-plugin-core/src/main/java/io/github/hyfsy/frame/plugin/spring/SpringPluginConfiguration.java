
package io.github.hyfsy.frame.plugin.spring;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.plugin.PluginResourceLoader;
import io.github.hyfsy.frame.plugin.resource.CompositePluginResourceLoader;
import io.github.hyfsy.frame.plugin.resource.DefaultPluginResourceLoader;
import io.github.hyfsy.frame.plugin.spring.controller.ControllerPluginControl;
import io.github.hyfsy.frame.plugin.spring.controller.RequestMappingSpecificationCustomizer;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import io.github.hyfsy.frame.plugin.config.PluginConfiguration;

/**
 * spring容器隔离型
 */
// @Configuration
@AutoConfigureBefore(PluginConfiguration.class)
@ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
public class SpringPluginConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PluginPackageContext pluginPackageContext() {
        return new PluginPackageContext();
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginResourceLoader pluginResourceLoader(PluginPackageContext pluginPackageContext) {
        CompositePluginResourceLoader compositePluginResourceLoader = new CompositePluginResourceLoader();
        compositePluginResourceLoader.addPluginResourceLoader(new DefaultPluginResourceLoader());
        compositePluginResourceLoader
            .addPluginResourceLoader(new SpringFactoriesPluginResourceLoader(pluginPackageContext)); // 替换
        return compositePluginResourceLoader;
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginPackageContextStatusListener
        pluginPackageContextStatusListener(PluginPackageContext pluginPackageContext) {
        return new PluginPackageContextStatusListener(pluginPackageContext);
    }

    // @Configuration
    @ConditionalOnClass(RequestMappingHandlerMapping.class)
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
    public static class ControllerPluginConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public RequestMappingSpecificationCustomizer defaultPluginSpecificationCustomizer() {
            return new RequestMappingSpecificationCustomizer();
        }

        @Bean
        @ConditionalOnMissingBean
        public ControllerPluginControl controllerPluginControl(PluginPackageContext pluginPackageContext) {
            return new ControllerPluginControl(pluginPackageContext);
        }
    }
}
