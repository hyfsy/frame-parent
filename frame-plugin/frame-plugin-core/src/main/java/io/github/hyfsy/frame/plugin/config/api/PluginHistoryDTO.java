
package io.github.hyfsy.frame.plugin.config.api;

public class PluginHistoryDTO {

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
