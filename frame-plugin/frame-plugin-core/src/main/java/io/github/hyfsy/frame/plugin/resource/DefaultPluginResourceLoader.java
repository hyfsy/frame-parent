
package io.github.hyfsy.frame.plugin.resource;

import java.net.URL;
import java.util.List;

import io.github.hyfsy.frame.common.spi.SpiLoader;
import io.github.hyfsy.frame.plugin.PluginResourceLoader;
import io.github.hyfsy.frame.plugin.api.Plugin;

public class DefaultPluginResourceLoader implements PluginResourceLoader {

    @Override
    public List<Plugin> loadPlugins(ClassLoader classLoader, URL url) {
        return SpiLoader.load(Plugin.class, classLoader);
    }
}
