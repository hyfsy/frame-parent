
package io.github.hyfsy.frame.plugin.spring;

import io.github.hyfsy.frame.plugin.Status;
import io.github.hyfsy.frame.plugin.StatusListener;
import io.github.hyfsy.frame.plugin.resource.PluginPackage;
import org.springframework.beans.BeansException;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.io.support.SpringFactoriesLoader;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 插件上下文内部的容器生命周期管理
 */
public class PluginPackageContextStatusListener implements StatusListener, ApplicationContextAware {

    private final PluginPackageContext pluginPackageContext;
    private final List<PluginSpecificationCustomizer> pluginSpecificationCustomizers = new ArrayList<>();

    public PluginPackageContextStatusListener(PluginPackageContext pluginPackageContext) {
        this.pluginPackageContext = pluginPackageContext;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.pluginSpecificationCustomizers
            .addAll(applicationContext.getBeansOfType(PluginSpecificationCustomizer.class).values());
    }

    @Override
    public void onStatus(Status status) {
        if (Status.Type.PACKAGE_CREATED.equals(status.getType())) {
            PluginPackage pluginPackage = (PluginPackage)status.getOrigin();
            PluginSpecification pluginSpecification =
                createPluginSpecification(pluginPackage.getUrl().getPath(), pluginPackage.getClassLoader());
            pluginPackageContext.addConfiguration(pluginSpecification);
        } else if (Status.Type.PACKAGE_DESTROYED.equals(status.getType())) {
            PluginPackage pluginPackage = (PluginPackage)status.getOrigin();
            String path = pluginPackage.getUrl().getPath();
            pluginPackageContext.destroyContext(path);
        }
    }

    protected PluginSpecification createPluginSpecification(String packagePath, ClassLoader classLoader) {

        PluginSpecification pluginSpecification = new PluginSpecification(packagePath);

        // package level
        // autoconfiguration
        List<String> autoConfigurationClasses =
            SpringFactoriesLoader.loadFactoryNames(EnableAutoConfiguration.class, classLoader);
        List<Class<?>> classes = autoConfigurationClasses.stream().map(n -> {
            try {
                return Class.forName(n, false, classLoader);
            } catch (ClassNotFoundException e) {
                throw new IllegalArgumentException("Failed to load class: " + n, e);
            }
        }).collect(Collectors.toList());
        pluginSpecification.addConfigurations(classes);

        // global level
        // default
        for (PluginSpecificationCustomizer customizer : pluginSpecificationCustomizers) {
            customizer.customize(pluginSpecification);
        }

        return pluginSpecification;
    }
}
