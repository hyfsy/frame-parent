
package io.github.hyfsy.frame.plugin.status;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginInfo;
import io.github.hyfsy.frame.plugin.Status;
import io.github.hyfsy.frame.plugin.StatusListener;
import io.github.hyfsy.frame.plugin.api.Plugin;
import io.github.hyfsy.frame.plugin.api.PluginLifecycle;

public class PluginLifecycleStatusListener implements StatusListener {

    @Override
    public void onStatus(Status status) {

        PluginInfo pluginInfo = status.getPluginInfo();
        if (pluginInfo == null) {
            return;
        }

        Plugin plugin = pluginInfo.getPlugin();
        if (!(plugin instanceof PluginLifecycle)) {
            return;
        }

        PluginLifecycle pluginLifecycle = (PluginLifecycle)plugin;
        switch (status.getType()) {
            case Status.Type.START_INSTALL:
                install(pluginLifecycle);
                break;
            case Status.Type.START_UNINSTALL:
                uninstall(pluginLifecycle);
                break;
            case Status.Type.START_ENABLE:
                enable(pluginLifecycle);
                break;
            case Status.Type.START_DISABLE:
                disable(pluginLifecycle);
                break;
            default:
                break;
        }

    }

    private void install(PluginLifecycle pluginLifecycle) {
        try {
            pluginLifecycle.init();
        } catch (Exception e) {
            Loggers.PLUGIN.error("Plugin init failed, name: {}", pluginLifecycle.getClass().getName());
        }
    }

    private void uninstall(PluginLifecycle pluginLifecycle) {
        try {
            pluginLifecycle.destroy();
        } catch (Exception e) {
            Loggers.PLUGIN.error("Plugin destroy failed, name: {}", pluginLifecycle.getClass().getName());
        }
    }

    private void enable(PluginLifecycle pluginLifecycle) {
        try {
            pluginLifecycle.enable();
        } catch (Exception e) {
            Loggers.PLUGIN.error("Plugin enable failed, name: {}", pluginLifecycle.getClass().getName());
        }
    }

    private void disable(PluginLifecycle pluginLifecycle) {
        try {
            pluginLifecycle.disable();
        } catch (Exception e) {
            Loggers.PLUGIN.error("Plugin disable failed, name: {}", pluginLifecycle.getClass().getName());
        }
    }
}
