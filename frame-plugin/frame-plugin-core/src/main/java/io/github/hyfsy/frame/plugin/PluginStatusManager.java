
package io.github.hyfsy.frame.plugin;

/**
 * 插件产生的错误等信息由监听器处理
 */
public interface PluginStatusManager {
    void addStatus(Status status);

    void addListener(StatusListener statusListener);

    void removeListener(StatusListener statusListener);
}
