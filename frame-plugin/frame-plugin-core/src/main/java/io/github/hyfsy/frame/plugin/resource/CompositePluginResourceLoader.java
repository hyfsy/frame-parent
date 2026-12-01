
package io.github.hyfsy.frame.plugin.resource;

import io.github.hyfsy.frame.plugin.PluginResourceLoader;
import io.github.hyfsy.frame.plugin.api.Plugin;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class CompositePluginResourceLoader implements PluginResourceLoader {

    private final List<PluginResourceLoader> pluginResourceLoaders = new ArrayList<>();

    public void addPluginResourceLoader(PluginResourceLoader pluginResourceLoader) {
        pluginResourceLoaders.add(pluginResourceLoader);
    }

    @Override
    public List<Plugin> loadPlugins(ClassLoader classLoader, URL url) {
        List<Plugin> plugins = new ArrayList<>();
        for (PluginResourceLoader pluginResourceLoader : pluginResourceLoaders) {
            plugins.addAll(pluginResourceLoader.loadPlugins(classLoader, url));
        }
        return plugins;
    }
}
