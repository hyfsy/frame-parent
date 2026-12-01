
package io.github.hyfsy.frame.plugin.control;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.PluginControlRegistry;
import io.github.hyfsy.frame.plugin.api.Plugin;

public class DefaultPluginControlRegistry implements PluginControlRegistry {

    // use String to avoid the difference of the classloader of the class
    private final Map<String, PluginControl<?>> controlMap = new ConcurrentHashMap<>();

    {
        controlMap.put(Plugin.class.getName(), DefaultPluginControl.DEFAULT);
    }

    @SuppressWarnings("unchecked")
    @Override
    public PluginControl<Plugin> getControl(Class<?> pluginClass) {
        return (PluginControl<Plugin>)controlMap.getOrDefault(pluginClass.getName(), DefaultPluginControl.DEFAULT);
    }

    @Override
    public void registerControl(Class<?> pluginClass, PluginControl<?> control) {
        PluginControl<?> oldControl = controlMap.put(pluginClass.getName(), control);

        Loggers.PLUGIN.info("Register plugin control: {}, pluginType: {}", control.getClass().getName(),
            pluginClass.getName());

        // 非默认control被重新设置
        if (oldControl != null && oldControl != DefaultPluginControl.DEFAULT && oldControl != control) {
            // log warn
            Loggers.PLUGIN.warn("PluginControl has been reset with non default, new type: {}, original type: {}",
                control.getClass().getName(), oldControl.getClass().getName());
        }
    }

    @Override
    public void unregisterControl(Class<?> pluginClass, PluginControl<?> control) {
        controlMap.remove(pluginClass.getName());

        Loggers.PLUGIN.info("Unregister plugin control: {}, pluginType: {}", control.getClass().getName(),
            pluginClass.getName());
    }
}
