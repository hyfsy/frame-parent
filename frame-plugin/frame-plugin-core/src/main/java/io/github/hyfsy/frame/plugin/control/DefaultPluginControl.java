
package io.github.hyfsy.frame.plugin.control;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.api.Plugin;
import io.github.hyfsy.frame.plugin.PluginControl;

public enum DefaultPluginControl implements PluginControl<Plugin> {

    DEFAULT;

    @Override
    public void enable(Plugin plugin) {
        Loggers.PLUGIN.warn(
            "Unexpected DefaultPluginControl enable, please add a PluginControl implementation to control your plugin: {}",
            plugin.getClass().getName());
    }

    @Override
    public void disable(Plugin plugin) {
        Loggers.PLUGIN.warn(
            "Unexpected DefaultPluginControl disable, please add a PluginControl implementation to control your plugin: {}",
            plugin.getClass().getName());
    }

}
