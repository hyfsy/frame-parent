
package io.github.hyfsy.frame.plugin.api;

/**
 * 自启动插件，无需 PluginControl
 */
public interface BootablePlugin extends Plugin {

    default void init() {}

    default void destroy() {}

    void enable();

    void disable();

}
