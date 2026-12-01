
package io.github.hyfsy.frame.plugin;

import java.util.HashMap;
import java.util.Map;

import io.github.hyfsy.frame.plugin.api.Plugin;
import io.github.hyfsy.frame.plugin.api.PluginDescription;

/**
 * 插件基本配置信息
 */
public class PluginInfo {

    private final Plugin plugin;
    private Map<String, Object> innerAttributes = new HashMap<>();

    public PluginInfo(Plugin plugin) {
        this.plugin = plugin;
        this.initDescription(plugin);
    }

    private void initDescription(Plugin plugin) {
        PluginDescription annotation = plugin.getClass().getAnnotation(PluginDescription.class);
        if (annotation == null) {
            return;
        }
        innerAttributes.put("chineseName", annotation.chineseName());
        innerAttributes.put("version", annotation.version());
        innerAttributes.put("supportVersion", annotation.supportVersion());
        innerAttributes.put("bizType", annotation.bizType());
        innerAttributes.put("dependencies", String.join(",", annotation.dependencies()));
        innerAttributes.put("description", annotation.description());
    }

    public String getName() {
        return plugin.name() != null ? plugin.name() : plugin.getClass().getName();
    }

    public boolean isActive() {
        return plugin.active();
    }

    public Plugin getPlugin() {
        return plugin;
    }

    public Map<String, Object> getAttributes() {
        return getAttributes(true);
    }

    public Map<String, Object> getAttributes(boolean includePluginAttributes) {
        Map<String, Object> attrs = new HashMap<>(innerAttributes);
        if (includePluginAttributes) {
            Map<String, Object> attributes = plugin.attributes();
            if (attributes != null) {
                attrs.putAll(plugin.attributes()); // prior
            }
        }
        return attrs;
    }

    public Object getAttribute(String key) {
        return getAttribute(key, true);
    }

    public Object getAttribute(String key, boolean includePluginAttributes) {
        Object value = innerAttributes.get(key);
        if (value == null && includePluginAttributes) {
            Map<String, Object> attributes = plugin.attributes();
            if (attributes != null) {
                value = attributes.get(key);
            }
        }
        return value;
    }

    public void setAttributes(Map<String, Object> attributes) {
        if (attributes == null) {
            innerAttributes = new HashMap<>();
        } else {
            innerAttributes = attributes;
        }
    }

    public void putAttribute(String key, Object value) {
        innerAttributes.put(key, value);
    }

    public void removeAttribute(String key) {
        innerAttributes.remove(key);
    }
}