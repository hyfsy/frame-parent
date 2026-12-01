
package io.github.hyfsy.frame.plugin.resource;

import io.github.hyfsy.frame.plugin.PluginInfo;
import io.github.hyfsy.frame.plugin.api.Plugin;

public class PluginInstance extends PluginInfo {

    private final PluginPackage pluginPackage;
    private final String version;

    private boolean installed;
    private boolean enabled;
    private Throwable ex;

    public PluginInstance(Plugin plugin, PluginPackage pluginPackage) {
        super(plugin);
        this.pluginPackage = pluginPackage;
        this.version = pluginPackage.createPluginVersion();
        pluginPackage.addPluginInstance(this);
    }

    public PluginPackage getPluginPackage() {
        return pluginPackage;
    }

    public PluginInstance copyFrom() {
        return new PluginInstance(this.getPlugin(), pluginPackage);
    }

    public boolean getInstalled() {
        return installed;
    }

    public boolean getEnabled() {
        return enabled;
    }

    public void setInstall() {
        installed = true;
    }

    public void setUninstall() {
        installed = false;
    }

    public void setEnable() {
        enabled = true;
    }

    public void setDisable() {
        enabled = false;
    }

    public void resetException() {
        setException(null);
    }

    public Throwable getException() {
        return ex;
    }

    public void setException(Throwable exception) {
        this.ex = exception;
    }

    public String getVersion() {
        return version;
    }

    public String toString() {
        return String.format("[n:%s][v:%s][i:%s][e:%s][ex:%s]", getName(), version, installed, enabled,
            ex == null ? null : ex.getMessage());
    }
}
