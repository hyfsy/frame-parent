
package io.github.hyfsy.frame.plugin.control;

import io.github.hyfsy.frame.plugin.api.BootablePlugin;
import io.github.hyfsy.frame.plugin.PluginControl;

import java.util.Map;

/**
 * 控制权交由插件
 */
public class BootablePluginControl implements PluginControl<BootablePlugin> {

    @Override
    public void enable(BootablePlugin plugin) {
        plugin.enable();
    }

    @Override
    public void disable(BootablePlugin plugin) {
        plugin.disable();
    }

    @Override
    public void install(BootablePlugin plugin, Map<String, Object> metadata) {
        plugin.init();
    }

    @Override
    public void uninstall(BootablePlugin plugin, Map<String, Object> metadata) {
        plugin.destroy();
    }
}
