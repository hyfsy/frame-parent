
package io.github.hyfsy.frame.plugin.spring.controller;

import io.github.hyfsy.frame.plugin.control.PluginControlThreadLocal;
import io.github.hyfsy.frame.plugin.spring.PluginPackageContext;
import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.api.spring.ControllerPlugin;
import org.springframework.context.ApplicationContext;

public class ControllerPluginControl implements PluginControl<ControllerPlugin> {

    private final PluginPackageContext pluginPackageContext;

    public ControllerPluginControl(PluginPackageContext pluginPackageContext) {
        this.pluginPackageContext = pluginPackageContext;
    }

    @Override
    public void enable(ControllerPlugin plugin) {
        getContext().getBean(RequestMappingRefresher.class).register(plugin.controllerClasses());
    }

    @Override
    public void disable(ControllerPlugin plugin) {
        getContext().getBean(RequestMappingRefresher.class).unregister(plugin.controllerClasses());
    }

    private ApplicationContext getContext() {
        String packagePath = PluginControlThreadLocal.getPackagePath();
        return pluginPackageContext.getContext(packagePath);
    }
}
