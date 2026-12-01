
package io.github.hyfsy.frame.plugin.config.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PluginPackageDTO {

    private String url;
    private Boolean builtIn;
    private String version;
    private String md5;
    private Map<String, Object> attributes;
    private List<PluginInstanceDTO> plugins;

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
            attributes = new HashMap<>();
        }
        return attributes;
    }

    public void setAttributes(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public List<PluginInstanceDTO> getPlugins() {
        if (plugins == null) {
            plugins = new ArrayList<>();
        }
        return plugins;
    }

    public void setPlugins(List<PluginInstanceDTO> plugins) {
        this.plugins = plugins;
    }
}
