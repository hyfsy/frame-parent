
package io.github.hyfsy.frame.plugin.config.api;

import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.*;

import io.github.hyfsy.frame.plugin.resource.PluginHistory;
import io.github.hyfsy.frame.plugin.resource.PluginInstance;
import io.github.hyfsy.frame.plugin.resource.PluginInstanceVersion;
import io.github.hyfsy.frame.plugin.resource.PluginPackage;
import io.github.hyfsy.frame.common.util.ExceptionUtil;

public class PluginServiceConverter {

    public static PluginPackageDTO convert(PluginPackage pluginPackage) {

        if (pluginPackage == null) {
            return null;
        }

        PluginPackageDTO pluginPackageDTO = new PluginPackageDTO();

        URL url = pluginPackage.getUrl();
        if (url != null) {
            pluginPackageDTO.setUrl(url.toString());
        }
        pluginPackageDTO.setBuiltIn(pluginPackage.isBuiltIn());
        pluginPackageDTO.setVersion(pluginPackage.getVersion());
        pluginPackageDTO.setMd5(pluginPackage.getMd5());
        pluginPackageDTO.setAttributes(pluginPackage.getAttributes());
        pluginPackageDTO.setPlugins(convertPackageInstances(pluginPackage.getInstances()));

        return pluginPackageDTO;
    }

    private static List<PluginInstanceDTO> convertPackageInstances(List<PluginInstance> pluginInstances) {

        if (pluginInstances == null) {
            return Collections.emptyList();
        }

        Set<String> names = new HashSet<>();
        List<PluginInstanceDTO> pluginInstanceDTOS = new ArrayList<>();
        for (PluginInstance pluginInstance : pluginInstances) {
            boolean add = names.add(pluginInstance.getName());
            if (!add) { // 重复忽略
                continue;
            }
            pluginInstanceDTOS.add(convert(pluginInstance, null));
        }

        return pluginInstanceDTOS;
    }

    public static PluginInstanceDTO convert(PluginInstance pluginInstance, PluginHistory history) {

        if (pluginInstance == null) {
            return null;
        }

        PluginInstanceDTO pluginInstanceDTO = new PluginInstanceDTO();

        pluginInstanceDTO.setException(ExceptionUtil.getExceptionStackTrace(pluginInstance.getException()));
        pluginInstanceDTO.setPluginClass(ObjectToClassString(pluginInstance.getPlugin()));
        pluginInstanceDTO.setName(pluginInstance.getName());
        pluginInstanceDTO.setActive(pluginInstance.isActive());
        Map<String, Object> map = pluginInstance.getAttributes();
        if (map != null) {
            pluginInstanceDTO.setAttributes(new LinkedHashMap<>(map));
        }
        pluginInstanceDTO.setVersion(pluginInstance.getVersion());
        pluginInstanceDTO.setInstalled(pluginInstance.getInstalled());
        pluginInstanceDTO.setEnabled(pluginInstance.getEnabled());
        pluginInstanceDTO.setHistory(convert(history));

        return pluginInstanceDTO;
    }

    private static List<PluginHistoryDTO> convert(PluginHistory history) {
        if (history == null) {
            return Collections.emptyList();
        }
        List<PluginHistoryDTO> versions = new ArrayList<>();
        for (PluginInstanceVersion version : history.getVersions()) {
            PluginHistoryDTO historyDTO = new PluginHistoryDTO();
            historyDTO.setVersion(version.getPluginInstance().getVersion());
            historyDTO
                .setLastModified(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(version.getTimestamp())));
            versions.add(historyDTO);
        }

        return versions;
    }

    private static String ObjectToClassString(Object o) {
        // return AopUtils.getTargetClass(o).getName();
        return o.getClass().getName();
    }
}
