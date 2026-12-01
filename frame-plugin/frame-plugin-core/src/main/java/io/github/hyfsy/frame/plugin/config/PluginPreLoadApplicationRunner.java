
package io.github.hyfsy.frame.plugin.config;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginManager;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.io.File;

public class PluginPreLoadApplicationRunner implements ApplicationRunner {

    private final PluginManager pluginManager;
    private final String pluginDir;

    public PluginPreLoadApplicationRunner(PluginManager pluginManager, String pluginDir) {
        this.pluginManager = pluginManager;
        this.pluginDir = pluginDir;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Loggers.PLUGIN.info("Plugin install start, pluginDir: {}", pluginDir);
        // 异步加载减少启动时间？
        pluginManager.installBuiltInPlugins(new File(pluginDir)); // 放此处延迟加载
        Loggers.PLUGIN.info("Plugin install finished.");
    }
}
