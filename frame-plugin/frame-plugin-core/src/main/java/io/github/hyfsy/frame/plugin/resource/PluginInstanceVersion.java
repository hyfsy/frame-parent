
package io.github.hyfsy.frame.plugin.resource;

public class PluginInstanceVersion {

    private final PluginInstance pluginInstance;
    private final long timestamp;
    private PluginInstanceVersion prev;
    private PluginInstanceVersion next;

    public PluginInstanceVersion(PluginInstance pluginInstance) {
        this.pluginInstance = pluginInstance;
        this.timestamp = System.currentTimeMillis();
    }

    public PluginInstance getPluginInstance() {
        return pluginInstance;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public PluginInstanceVersion getPrev() {
        return prev;
    }

    public void setPrev(PluginInstanceVersion prev) {
        this.prev = prev;
    }

    public PluginInstanceVersion getNext() {
        return next;
    }

    public void setNext(PluginInstanceVersion next) {
        this.next = next;
    }
}