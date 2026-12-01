
package io.github.hyfsy.frame.plugin.api;

public interface PluginLifecycle {

    default void init() {}

    default void destroy() {}

    default void enable() {}

    default void disable() {}

}
