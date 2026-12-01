
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.plugin.api.Plugin;

import java.net.URL;
import java.util.List;

public interface PluginResourceLoader {

    List<Plugin> loadPlugins(ClassLoader classLoader, URL url);

}
