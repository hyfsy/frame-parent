
package io.github.hyfsy.frame.plugin.demo.app;

import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.demo.api.TestPlugin;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 简单的打印逻辑
 */
@Component
public class DemoPluginControl implements PluginControl<TestPlugin> {

    @Override
    public void install(TestPlugin plugin, Map<String, Object> attributes) {
        attributes.put("installed", true);
        attributes.remove("uninstalled");
    }

    @Override
    public void uninstall(TestPlugin plugin, Map<String, Object> attributes) {
        attributes.remove("installed");
        attributes.put("uninstalled", true);
    }

    @Override
    public void enable(TestPlugin plugin) {
        System.out.println("插件启用：" + plugin.getDescription());
    }

    @Override
    public void disable(TestPlugin plugin) {
        System.out.println("插件禁用：" + plugin.getDescription());
    }
}
