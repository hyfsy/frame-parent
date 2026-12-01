
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.plugin.control.DefaultPluginControlRegistry;
import io.github.hyfsy.frame.plugin.resource.DefaultPluginResourceLoader;
import io.github.hyfsy.frame.plugin.status.DefaultPluginStatusManager;

public class PluginConfig {

    private PluginControlRegistry pluginControlRegistry = new DefaultPluginControlRegistry();
    private PluginResourceLoader pluginResourceLoader = new DefaultPluginResourceLoader();
    private PluginStatusManager pluginStatusManager = new DefaultPluginStatusManager();
    private int maxHistorySize = PluginConstants.DEFAULT_MAX_HISTORY_SIZE;

    public PluginControlRegistry getPluginControlRegistry() {
        return pluginControlRegistry;
    }

    public void setPluginControlRegistry(PluginControlRegistry pluginControlRegistry) {
        this.pluginControlRegistry = pluginControlRegistry;
    }

    public PluginResourceLoader getPluginResourceLoader() {
        return pluginResourceLoader;
    }

    public void setPluginResourceLoader(PluginResourceLoader pluginResourceLoader) {
        this.pluginResourceLoader = pluginResourceLoader;
    }

    public PluginStatusManager getPluginStatusManager() {
        return pluginStatusManager;
    }

    public void setPluginStatusManager(PluginStatusManager pluginStatusManager) {
        this.pluginStatusManager = pluginStatusManager;
    }

    public int getMaxHistorySize() {
        return maxHistorySize;
    }

    public void setMaxHistorySize(int maxHistorySize) {
        this.maxHistorySize = maxHistorySize;
    }
}
