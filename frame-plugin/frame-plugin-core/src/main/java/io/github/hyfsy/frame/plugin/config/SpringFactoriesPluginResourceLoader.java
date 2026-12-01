
package io.github.hyfsy.frame.plugin.config;

import io.github.hyfsy.frame.plugin.PluginResourceLoader;
import io.github.hyfsy.frame.plugin.api.Plugin;
import org.springframework.context.ApplicationContext;
import org.springframework.core.io.support.SpringFactoriesLoader;

import java.net.URL;
import java.util.List;

public class SpringFactoriesPluginResourceLoader implements PluginResourceLoader {

    private final ApplicationContext context;

    public SpringFactoriesPluginResourceLoader(ApplicationContext context) {
        this.context = context;
    }

    @Override
    public List<Plugin> loadPlugins(ClassLoader classLoader, URL url) {
        List<Plugin> plugins = SpringFactoriesLoader.loadFactories(Plugin.class, classLoader);
        for (Plugin plugin : plugins) {
            context.getAutowireCapableBeanFactory().autowireBean(plugin);
            context.getAutowireCapableBeanFactory().initializeBean(plugin, plugin.getClass().getName());
        }
        return plugins;
    }
}
