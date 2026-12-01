
package io.github.hyfsy.frame.plugin.spring;

import java.net.URL;
import java.util.List;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.io.support.SpringFactoriesLoader;

import io.github.hyfsy.frame.plugin.PluginResourceLoader;
import io.github.hyfsy.frame.plugin.api.Plugin;

public class SpringFactoriesPluginResourceLoader implements PluginResourceLoader {

    private final PluginPackageContext pluginPackageContext;

    public SpringFactoriesPluginResourceLoader(PluginPackageContext pluginPackageContext) {
        this.pluginPackageContext = pluginPackageContext;
    }

    @Override
    public List<Plugin> loadPlugins(ClassLoader classLoader, URL url) {
        List<Plugin> plugins = SpringFactoriesLoader.loadFactories(Plugin.class, classLoader);
        AnnotationConfigApplicationContext context = this.pluginPackageContext.getContext(url.getPath());
        for (Plugin plugin : plugins) {
            context.getAutowireCapableBeanFactory().autowireBean(plugin);
            context.getAutowireCapableBeanFactory().initializeBean(plugin, plugin.getClass().getName());
        }
        return plugins;
    }
}
