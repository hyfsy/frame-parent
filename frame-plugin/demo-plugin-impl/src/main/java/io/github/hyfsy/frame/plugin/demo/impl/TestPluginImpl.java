
package io.github.hyfsy.frame.plugin.demo.impl;

import io.github.hyfsy.frame.plugin.api.PluginDescription;
import io.github.hyfsy.frame.plugin.demo.api.TestPlugin;

@PluginDescription(
        chineseName = "测试插件",
        supportVersion = "1.0.0+",
        bizType = "test",
        dependencies = {},
        description = "测试用插件"
)
public class TestPluginImpl implements TestPlugin {

    private final long timestamp;

    public TestPluginImpl() {
        timestamp = System.currentTimeMillis();
    }

    @Override
    public String name() {
        return "TEST_PLUGIN"; // 指定一个唯一的名称
    }

    @Override
    public String getDescription() {
        return toString(); // 简单的输出内容
    }

    @Override
    public String toString() {
        return "[name=" + name() + ", v=" + timestamp + "]";
    }
}
