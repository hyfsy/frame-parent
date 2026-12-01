
package io.github.hyfsy.frame.plugin;

import java.io.File;

public class Main {

    public static void main(String[] args) throws Exception {

        File homeJar = new File("C:\\Users\\user\\.plugins\\demo-plugin-impl-1.0.0-SNAPSHOT.jar");
        File reloadJar = homeJar;
        File newJar = new File("C:\\Users\\user\\Desktop\\demo-plugin-impl-1.0.0-SNAPSHOT-副本.jar");
        String pluginName = "TEST_PLUGIN";

        PluginManager pluginManager = new PluginManager();
        pluginManager.installBuiltInPlugins(new File(PluginConstants.DEFAULT_PLUGIN_DIR));

        pluginManager.uninstallPlugin(pluginName);
        pluginManager.installPlugins(newJar);
        pluginManager.installPlugins(newJar);
        pluginManager.disablePlugin(pluginName);
        pluginManager.enablePlugin(pluginName);
        pluginManager.disablePlugins(homeJar);
        pluginManager.enablePlugins(homeJar);
        pluginManager.reloadPlugin(reloadJar);
        pluginManager.uninstallPlugins(homeJar);
        pluginManager.uninstallPlugins(newJar);
        pluginManager.reloadPlugin(reloadJar);

        pluginManager.uninstallAllPlugins();

    }
}
