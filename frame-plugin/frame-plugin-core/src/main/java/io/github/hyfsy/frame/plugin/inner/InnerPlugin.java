
package io.github.hyfsy.frame.plugin.inner;

import io.github.hyfsy.frame.plugin.PluginConfig;
import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.resource.PluginHistory;
import io.github.hyfsy.frame.plugin.resource.PluginInstance;
import io.github.hyfsy.frame.plugin.resource.PluginInstanceVersion;
import io.github.hyfsy.frame.plugin.api.Plugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class InnerPlugin {

    private final PluginConfig   pluginConfig;
    private final PluginHistory  history;
    private final InnerControl   innerControl;
    private final PluginInstance originPlugin;
    private       PluginInstance currentPlugin;

    public InnerPlugin(PluginConfig pluginConfig, PluginInstance pluginInstance) {
        this.pluginConfig = pluginConfig;
        this.history = new PluginHistory(pluginConfig.getMaxHistorySize());
        this.innerControl = new InnerControl(pluginConfig);
        this.originPlugin = pluginInstance.getPluginPackage().isBuiltIn() ? pluginInstance : null;
        this.currentPlugin = pluginInstance;
    }

    /**
     * 升级不启动
     * 
     * @param newPlugin 新版本插件
     */
    public synchronized void upgradePlugin(PluginInstance newPlugin) {
        if (newPlugin == currentPlugin) {
            return;
        }
        // 卸载之前的插件
        uninstall();
        history.addVersion(currentPlugin);
        this.currentPlugin = newPlugin;
    }

    public synchronized void rollbackPlugin() {
        PluginInstanceVersion latestVersion = history.getLatestVersion();
        if (latestVersion == null) {
            return;
        }
        upgradePlugin(latestVersion.getPluginInstance().copyFrom());
        install();
    }

    public synchronized void rollbackPlugin(String version) {
        PluginInstanceVersion historyVersion = history.getVersion(version);
        if (historyVersion == null) {
            return;
        }
        upgradePlugin(historyVersion.getPluginInstance().copyFrom());
        install();
    }

    public synchronized void install() {
        for (Class<?> pluginClass : getPluginClasses()) {
            PluginControl<Plugin> control = getPluginControl(pluginClass);
            innerControl.install(control, this);
        }
    }

    public synchronized void uninstall(String version) {
        // 当前插件不是最新的插件，没必要卸载
        if (!currentPlugin.getVersion().equals(version)) {
            return;
        }
        // 版本移除
        uninstall();
    }

    private void uninstall() {
        // 版本移除
        for (Class<?> pluginClass : getPluginClasses()) {
            PluginControl<Plugin> control = getPluginControl(pluginClass);
            innerControl.uninstall(control, this);
        }
    }

    public synchronized void enable(String version) {
        // 当前插件不是最新的插件，没必要启用
        if (!currentPlugin.getVersion().equals(version)) {
            return;
        }
        enable();
    }

    private void enable() {
        for (Class<?> pluginClass : getPluginClasses()) {
            PluginControl<Plugin> control = getPluginControl(pluginClass);
            innerControl.enable(control, this);
        }
    }

    public synchronized void disable(String version) {
        // 当前插件不是最新的插件，没必要禁用
        if (!currentPlugin.getVersion().equals(version)) {
            return;
        }
        disable();
    }

    private void disable() {
        for (Class<?> pluginClass : getPluginClasses()) {
            PluginControl<Plugin> control = getPluginControl(pluginClass);
            innerControl.disable(control, this);
        }
    }

    private PluginControl<Plugin> getPluginControl(Class<?> pluginClass) {
        return pluginConfig.getPluginControlRegistry().getControl(pluginClass);
    }

    public synchronized PluginInstance getCurrentPlugin() {
        return currentPlugin;
    }

    public synchronized List<Class<?>> getPluginClasses() {
        return extractPluginInterfaces(currentPlugin.getPlugin());
    }

    public synchronized PluginHistory getHistory() {
        return history;
    }

    private static List<Class<?>> extractPluginInterfaces(Plugin plugin) {
        Set<Class<?>> classes = new HashSet<>();
        Class<?> clazz = plugin.getClass();
        extractInterfaces(clazz, classes);
        classes.removeIf(c -> !Plugin.class.isAssignableFrom(c));
        classes.remove(Plugin.class);
        if (classes.isEmpty()) {
            classes.add(Plugin.class); // make sure be controlled
        }
        return new ArrayList<>(classes);
    }

    private static void extractInterfaces(Class<?> clazz, Set<Class<?>> classes) {
        while (clazz != null && clazz != Object.class) {
            Class<?>[] interfaces = clazz.getInterfaces();
            for (Class<?> inter : interfaces) {
                classes.add(inter);
                extractInterfaces(inter, classes);
            }
            clazz = clazz.getSuperclass();
        }
    }
}
