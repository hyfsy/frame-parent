
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.plugin.resource.PluginInstance;

import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class PluginInstanceResult {

    private String name;
    private Class<?> pluginClass;
    private boolean active;
    private Map<String, Object> attributes;
    private String version;
    private boolean installed;
    private boolean enabled;
    private Throwable exception;

    private URL packageUrl;
    private boolean packageBuiltIn;

    public static List<PluginInstanceResult> of(List<PluginInstance> pluginInstances) {
        return pluginInstances.stream().map(PluginInstanceResult::of).collect(Collectors.toList());
    }

    public static PluginInstanceResult of(PluginInstance pluginInstance) {
        PluginInstanceResult result = new PluginInstanceResult();
        result.setName(pluginInstance.getName());
        result.setPluginClass(pluginInstance.getPlugin().getClass());
        result.setActive(pluginInstance.isActive());
        result.setAttributes(Collections.unmodifiableMap(pluginInstance.getAttributes()));
        result.setVersion(pluginInstance.getVersion());
        result.setInstalled(pluginInstance.getInstalled());
        result.setEnabled(pluginInstance.getEnabled());
        result.setException(pluginInstance.getException());
        result.setPackageUrl(pluginInstance.getPluginPackage().getUrl());
        result.setPackageBuiltIn(pluginInstance.getPluginPackage().isBuiltIn());
        return result;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Class<?> getPluginClass() {
        return pluginClass;
    }

    public void setPluginClass(Class<?> pluginClass) {
        this.pluginClass = pluginClass;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public boolean isInstalled() {
        return installed;
    }

    public void setInstalled(boolean installed) {
        this.installed = installed;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Throwable getException() {
        return exception;
    }

    public void setException(Throwable exception) {
        this.exception = exception;
    }

    public URL getPackageUrl() {
        return packageUrl;
    }

    public void setPackageUrl(URL packageUrl) {
        this.packageUrl = packageUrl;
    }

    public boolean isPackageBuiltIn() {
        return packageBuiltIn;
    }

    public void setPackageBuiltIn(boolean packageBuiltIn) {
        this.packageBuiltIn = packageBuiltIn;
    }
}
