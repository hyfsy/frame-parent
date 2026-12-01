

package io.github.hyfsy.frame.plugin.config;

import java.util.List;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.plugin.config.api.PluginController;
import io.github.hyfsy.frame.plugin.config.api.PluginExceptionTranslator;
import io.github.hyfsy.frame.plugin.config.api.PluginService;
import io.github.hyfsy.frame.plugin.resource.CompositePluginResourceLoader;
import io.github.hyfsy.frame.plugin.resource.DefaultPluginResourceLoader;
import io.github.hyfsy.frame.plugin.status.DefaultPluginStatusManager;
import io.github.hyfsy.frame.plugin.status.LogReportStatusListener;
import io.github.hyfsy.frame.plugin.status.PluginLifecycleStatusListener;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.ClassUtils;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.github.hyfsy.frame.api.model.ApiResultV4;
import io.github.hyfsy.frame.plugin.*;
import io.github.hyfsy.frame.plugin.control.*;

import javax.sql.DataSource;

/**
 * @author hyf
 * @since 1.0.0
 */
@Configuration
@ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
@EnableConfigurationProperties(PluginProperties.class)
public class PluginConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public PluginManager pluginManager(PluginConfig pluginConfig) {
        return new PluginManager(pluginConfig);
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginConfig pluginConfig(PluginProperties pluginProperties, PluginControlRegistry pluginControlRegistry,
        PluginResourceLoader pluginResourceLoader, PluginStatusManager pluginStatusManager) {
        PluginConfig pluginConfig = new PluginConfig();
        pluginConfig.setPluginControlRegistry(pluginControlRegistry);
        pluginConfig.setPluginResourceLoader(pluginResourceLoader);
        pluginConfig.setPluginStatusManager(pluginStatusManager);
        pluginConfig.setMaxHistorySize(pluginProperties.getMaxHistory());
        return pluginConfig;
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginControlRegistry
        pluginControlRegistry(@Autowired(required = false) List<PluginControl<?>> pluginControls) {
        PluginControlRegistry registry = new DefaultPluginControlRegistry();
        boolean exists = aopUtilsExists();
        for (PluginControl<?> control : pluginControls) {
            Class<?> controlClass = exists ? ProxyClassUnWrapper.getTargetClass(control) : control.getClass();
            Class<?> pluginClass = ControlPluginTypeDetector.detectPluginClass(controlClass);
            registry.registerControl(pluginClass, control);
        }
        return registry;
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginResourceLoader pluginResourceLoader(ApplicationContext context) {
        CompositePluginResourceLoader compositePluginResourceLoader = new CompositePluginResourceLoader();
        compositePluginResourceLoader.addPluginResourceLoader(new DefaultPluginResourceLoader());
        compositePluginResourceLoader.addPluginResourceLoader(new SpringFactoriesPluginResourceLoader(context));
        return compositePluginResourceLoader;
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginStatusManager pluginStatusManager(@Autowired(required = false) List<StatusListener> statusListeners) {
        DefaultPluginStatusManager statusManager = new DefaultPluginStatusManager();
        statusListeners.forEach(statusManager::addListener);
        return statusManager;
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.control.bootable.enabled",
        matchIfMissing = true)
    public BootablePluginControl bootablePluginControl() {
        return new BootablePluginControl();
    }

    @Bean
    @ConditionalOnClass(name = {"org.aopalliance.aop.Advice", "org.springframework.aop.framework.ProxyConfig"})
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.control.simple-aop.enabled",
        matchIfMissing = true)
    public SimpleAopPluginControl simpleAopPluginControl() {
        return new SimpleAopPluginControl();
    }

    @Bean
    @ConditionalOnClass(name = {"org.aopalliance.aop.Advice", "org.springframework.aop.framework.ProxyConfig"})
    @ConditionalOnMissingBean
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.control.simple-aop.enabled",
        matchIfMissing = true)
    public SimpleAopPluginAutoProxyCreator simpleAopPluginAutoProxyCreator() {
        return new SimpleAopPluginAutoProxyCreator();
    }

    @Bean
    @ConditionalOnMissingBean
    public LogReportStatusListener logReportStatusListener() {
        return new LogReportStatusListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginLifecycleStatusListener pluginLifecycleStatusListener() {
        return new PluginLifecycleStatusListener();
    }

    @Bean
    @ConditionalOnMissingBean
    public PluginPreLoadApplicationRunner pluginPreLoadApplicationRunner(PluginManager pluginManager, PluginProperties pluginProperties) {
        return new PluginPreLoadApplicationRunner(pluginManager, pluginProperties.getLoadDir());
    }

    private boolean aopUtilsExists() {
        try {
            ClassUtils.forName("org.springframework.aop.support.AopUtils", getClass().getClassLoader());
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }

    private static class ProxyClassUnWrapper {
        public static Class<?> getTargetClass(Object o) {
            return AopUtils.getTargetClass(o);
        }
    }

    @Configuration
    @ConditionalOnClass(value = {WebMvcConfigurer.class, ApiResultV4.class})
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
    public static class PluginApiConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public PluginController pluginController(PluginService pluginService) {
            return new PluginController(pluginService);
        }

        @Bean
        @ConditionalOnMissingBean
        public PluginService pluginService(PluginManager pluginManager) {
            return new PluginService(pluginManager);
        }

        @Bean
        @ConditionalOnMissingBean
        public PluginExceptionTranslator pluginExceptionTranslator() {
            return new PluginExceptionTranslator();
        }
    }

    @Configuration
    @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.enabled", matchIfMissing = true)
    @AutoConfigureAfter(DataSourceAutoConfiguration.class)
    public static class SqlPluginControlConfiguration {
        @Bean
        @ConditionalOnMissingBean
        @ConditionalOnProperty(prefix = FrameConstants.PROPERTY_PREFIX, value = "plugin.control.sql.enabled",
                matchIfMissing = true)
        // @ConditionalOnBean(DataSource.class)
        public SqlPluginControl sqlPluginControl(@Autowired(required = false) DataSource dataSource, PluginProperties pluginProperties) {
            return new SqlPluginControl(dataSource, pluginProperties);
        }
    }
}
