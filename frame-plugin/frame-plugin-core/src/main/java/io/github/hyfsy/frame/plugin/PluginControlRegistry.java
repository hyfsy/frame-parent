
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.plugin.api.Plugin;

public interface PluginControlRegistry {

    PluginControl<Plugin> getControl(Class<?> pluginClass);

    void registerControl(Class<?> pluginClass, PluginControl<?> control);

    void unregisterControl(Class<?> pluginClass, PluginControl<?> control);
}
