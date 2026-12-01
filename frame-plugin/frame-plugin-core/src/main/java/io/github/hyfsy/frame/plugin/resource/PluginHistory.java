
package io.github.hyfsy.frame.plugin.resource;

import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class PluginHistory {

    private final int maxHistorySize;

    private final LinkedList<PluginInstanceVersion> versions = new LinkedList<>();

    public PluginHistory(int maxHistorySize) {
        if (maxHistorySize <= 0) {
            throw new IllegalArgumentException("maxHistorySize must greater than 0");
        }
        this.maxHistorySize = maxHistorySize;
    }

    public PluginInstanceVersion getOldestVersion() {
        if (CollectionUtils.isEmpty(versions)) {
            return null;
        }
        return versions.getLast();
    }

    public PluginInstanceVersion getLatestVersion() {
        if (CollectionUtils.isEmpty(versions)) {
            return null;
        }
        return versions.getFirst();
    }

    public PluginInstanceVersion getVersion(String pluginVersion) {
        for (PluginInstanceVersion version : versions) {
            if (version.getPluginInstance().getVersion().equals(pluginVersion)) {
                return version;
            }
        }
        return null;
    }

    public void addVersion(PluginInstance pluginInstance) {
        while (versions.size() >= maxHistorySize) {
            versions.removeLast();
            versions.getLast().setNext(null);
        }
        PluginInstanceVersion version = new PluginInstanceVersion(pluginInstance);
        PluginInstanceVersion first = null;
        if (!CollectionUtils.isEmpty(versions)) {
            first = versions.getFirst();
            first.setPrev(version);
        }
        version.setPrev(null);
        version.setNext(first);
        versions.addFirst(version);
    }

    public List<PluginInstanceVersion> getVersions() {
        return Collections.unmodifiableList(versions);
    }
}
