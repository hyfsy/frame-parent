
package io.github.hyfsy.frame.plugin.client.v4.response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PluginPackageResponse {

    private String url;
    private Boolean builtIn;
    private String version;
    private String md5;
    private Map<String, Object> attributes;
    private List<PluginInstance> plugins;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public Boolean getBuiltIn() {
        return builtIn;
    }

    public void setBuiltIn(Boolean builtIn) {
        this.builtIn = builtIn;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public Map<String, Object> getAttributes() {
        if (attributes == null) {
            return new HashMap<>();
        }
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public List<PluginInstance> getPlugins() {
        if (plugins == null) {
            return new ArrayList<>();
        }
        return plugins;
    }

    public void setPlugins(List<PluginInstance> plugins) {
        this.plugins = plugins;
    }

    public static class PluginInstance {

        private String name;
        private String pluginClass;
        private Boolean active;
        private Map<String, Object> attributes;
        private String version;
        private Boolean installed;
        private Boolean enabled;
        private String exception;
        private List<PluginHistory> history;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getPluginClass() {
            return pluginClass;
        }

        public void setPluginClass(String pluginClass) {
            this.pluginClass = pluginClass;
        }

        public Boolean getActive() {
            return active;
        }

        public void setActive(Boolean active) {
            this.active = active;
        }

        public Map<String, Object> getAttributes() {
            if (attributes == null) {
                attributes = new HashMap<>();
            }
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

        public Boolean getInstalled() {
            return installed;
        }

        public void setInstalled(Boolean installed) {
            this.installed = installed;
        }

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }

        public String getException() {
            return exception;
        }

        public void setException(String exception) {
            this.exception = exception;
        }

        public List<PluginHistory> getHistory() {
            if (history == null) {
                return new ArrayList<>();
            }
            return history;
        }

        public void setHistory(List<PluginHistory> history) {
            this.history = history;
        }
    }

    public static class PluginHistory {

        private String version;
        private String lastModified;

        public String getVersion() {
            return version;
        }

        public void setVersion(String version) {
            this.version = version;
        }

        public String getLastModified() {
            return lastModified;
        }

        public void setLastModified(String lastModified) {
            this.lastModified = lastModified;
        }
    }
}
