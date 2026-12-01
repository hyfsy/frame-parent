
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.plugin.api.Plugin;

import java.util.Map;

public interface PluginControl<P extends Plugin> {

    /**
     * 插件功能启禁用
     * 
     * @param plugin 插件
     */
    void enable(P plugin);

    /**
     * 插件功能启禁用
     *
     * @param plugin 插件
     */
    void disable(P plugin);

    /**
     * 插件环境准备
     * 
     * @param plugin 插件
     * @param attributes 插件元数据，不包含插件扩展配置
     */
    default void install(P plugin, Map<String, Object> attributes) {}

    /**
     * 插件环境准备
     *
     * @param plugin 插件
     * @param attributes 插件元数据，不包含插件扩展配置
     */
    default void uninstall(P plugin, Map<String, Object> attributes) {}

}
