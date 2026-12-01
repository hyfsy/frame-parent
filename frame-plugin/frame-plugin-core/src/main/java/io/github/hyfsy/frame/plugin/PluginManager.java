
package io.github.hyfsy.frame.plugin;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import io.github.hyfsy.frame.plugin.resource.PluginInstance;
import io.github.hyfsy.frame.plugin.resource.PluginPackage;
import io.github.hyfsy.frame.plugin.api.Plugin;
import io.github.hyfsy.frame.plugin.inner.InnerPlugin;

/**
 * 注意非线程安全
 */
public class PluginManager {

    private final PluginConfig pluginConfig;

    // file -> package
    private final Map<File, PluginPackage> pluginPackageMap = new ConcurrentHashMap<>();

    // name -> plugin
    private final Map<String, InnerPlugin> pluginInstanceMap = new ConcurrentHashMap<>();

    public PluginManager() {
        this(new PluginConfig());
    }

    public PluginManager(PluginConfig pluginConfig) {
        this.pluginConfig = pluginConfig;
    }

    public List<PluginInstanceResult> installBuiltInPlugins(File file) {
        return installPlugins(file, true);
    }

    public List<PluginInstanceResult> installPlugins(File file) {
        return installPlugins(file, false);
    }

    private List<PluginInstanceResult> installPlugins(File file, boolean builtIn) {
        List<File> files = PluginUtil.getPluginFiles(file);
        if (files.isEmpty()) {
            Loggers.PLUGIN.warn("no plugin exist in path: {}", file.getAbsolutePath());
            return Collections.emptyList();
        }

        List<PluginInstance> pluginInstances = new ArrayList<>();
        List<PluginInstance> existPluginInstances = new ArrayList<>();
        Map<File, PluginPackage> tempPluginPackageMap = new HashMap<>(); // 防止createPluginPackage出错导致数据不一致
        for (File f : files) {
            PluginPackage existPackage = pluginPackageMap.get(f);
            if (existPackage != null) { // 已安装过
                existPluginInstances.addAll(existPackage.getInstances());
                continue;
            }
            PluginPackage pluginPackage = createPluginPackage(f, builtIn);
            tempPluginPackageMap.put(f, pluginPackage);
            pluginInstances.addAll(pluginPackage.getInstances());
        }

        logPluginInfo(tempPluginPackageMap);

        pluginPackageMap.putAll(tempPluginPackageMap);
        installPlugins(pluginInstances);
        pluginInstances.addAll(existPluginInstances);
        return PluginInstanceResult.of(pluginInstances);
    }

    public List<PluginInstanceResult> reloadPlugin(File file) {
        PluginPackage existPackage = pluginPackageMap.get(file);
        if (existPackage != null) { // 已安装过
            file = PluginUtil.createTempFile(file);
        }
        return installPlugins(file);
    }

    public PluginInstanceResult rollbackPlugin(String name) {
        InnerPlugin innerPlugin = getInnerPlugin(name);
        innerPlugin.rollbackPlugin();
        return PluginInstanceResult.of(innerPlugin.getCurrentPlugin());
    }

    public PluginInstanceResult rollbackPlugin(String name, String version) {
        InnerPlugin innerPlugin = getInnerPlugin(name);
        innerPlugin.rollbackPlugin(version);
        return PluginInstanceResult.of(innerPlugin.getCurrentPlugin());
    }

    public PluginInstanceResult uninstallPlugin(String name) {
        InnerPlugin innerPlugin = getInnerPlugin(name);
        PluginInstance instance = innerPlugin.getCurrentPlugin();
        uninstallPlugins(Collections.singletonList(instance));
        return PluginInstanceResult.of(instance);
    }

    public List<PluginInstanceResult> uninstallPlugins(File file) {
        PluginPackage pluginPackage = getPluginPackage(file);
        List<PluginInstance> instances = pluginPackage.getInstances();
        uninstallPlugins(instances);
        pluginPackage.destroy(); // jar包删除
        pluginPackageMap.remove(file);
        Status status = new Status().setLevel(Status.Level.INFO).setType(Status.Type.PACKAGE_DESTROYED)
            .setMessage("destroy plugin package success").setOrigin(pluginPackage);
        pluginConfig.getPluginStatusManager().addStatus(status);
        return PluginInstanceResult.of(instances);
    }

    public void uninstallAllPlugins() {
        pluginInstanceMap.forEach((s, p) -> p.uninstall(p.getCurrentPlugin().getVersion()));
        pluginInstanceMap.clear();
        pluginPackageMap.forEach((f, p) -> p.destroy());
        pluginPackageMap.clear();
    }

    public PluginInstanceResult enablePlugin(String name) {
        InnerPlugin innerPlugin = getInnerPlugin(name);
        PluginInstance instance = innerPlugin.getCurrentPlugin();
        enablePlugins(Collections.singletonList(instance));
        return PluginInstanceResult.of(instance);
    }

    public List<PluginInstanceResult> enablePlugins(File file) {
        PluginPackage pluginPackage = getPluginPackage(file);
        List<PluginInstance> instances = pluginPackage.getInstances();
        enablePlugins(instances);
        return PluginInstanceResult.of(instances);
    }

    public PluginInstanceResult disablePlugin(String name) {
        InnerPlugin innerPlugin = getInnerPlugin(name);
        PluginInstance instance = innerPlugin.getCurrentPlugin();
        disablePlugins(Collections.singletonList(instance));
        return PluginInstanceResult.of(instance);
    }

    public List<PluginInstanceResult> disablePlugins(File file) {
        PluginPackage pluginPackage = getPluginPackage(file);
        List<PluginInstance> instances = pluginPackage.getInstances();
        disablePlugins(instances);
        return PluginInstanceResult.of(instances);
    }

    // public PluginPackageResult uninstallPackage(String name) {
    //     PluginPackage pluginPackage = getPackageByName(name);
    //     File file = getFileByName(name);
    //     uninstallPlugins(file);
    //     return PluginPackageResult.of(pluginPackage);
    // }
    //
    // public PluginPackageResult enablePackage(String name) {
    //     PluginPackage pluginPackage = getPackageByName(name);
    //     File file = getFileByName(name);
    //     enablePlugins(file);
    //     return PluginPackageResult.of(pluginPackage);
    // }
    //
    // public PluginPackageResult disablePackage(String name) {
    //     PluginPackage pluginPackage = getPackageByName(name);
    //     File file = getFileByName(name);
    //     disablePlugins(file);
    //     return PluginPackageResult.of(pluginPackage);
    // }
    //
    // private File getFileByName(String name) {
    //     for (Map.Entry<File, PluginPackage> entry : getPluginPackageMap().entrySet()) {
    //         String pluginName = (String)entry.getValue().getAttributes().get("name");
    //         if (!StringUtils.hasText(pluginName)) {
    //             pluginName = (String)entry.getValue().getAttributes().get("chineseName");
    //         }
    //         if (!StringUtils.hasText(pluginName)) {
    //             continue;
    //         }
    //         if (name.equals(pluginName)) {
    //             return entry.getKey();
    //         }
    //     }
    //     throw new PluginPackageNotFoundException(new File(name)); // TODO
    // }
    //
    // private PluginPackage getPackageByName(String name) {
    //     for (Map.Entry<File, PluginPackage> entry : getPluginPackageMap().entrySet()) {
    //         String pluginName = (String)entry.getValue().getAttributes().get("name");
    //         if (!StringUtils.hasText(pluginName)) {
    //             pluginName = (String)entry.getValue().getAttributes().get("chineseName");
    //         }
    //         if (!StringUtils.hasText(pluginName)) {
    //             continue;
    //         }
    //         if (name.equals(pluginName)) {
    //             return entry.getValue();
    //         }
    //     }
    //     throw new PluginPackageNotFoundException(new File(name)); // TODO
    // }

    /**
     * 仅内部使用
     *
     * @return 插件包映射
     */
    public Map<File, PluginPackage> getPluginPackageMap() {
        return Collections.unmodifiableMap(pluginPackageMap);
    }

    /**
     * 仅内部使用
     *
     * @return 插件实例映射
     */
    public Map<String, InnerPlugin> getPluginInstanceMap() {
        return Collections.unmodifiableMap(pluginInstanceMap);
    }

    private PluginPackage getPluginPackage(File file) {
        PluginPackage pluginPackage = getPluginPackageMap().get(file);
        if (pluginPackage == null) {
            throw new PluginPackageNotFoundException(file);
        }
        return pluginPackage;
    }

    private InnerPlugin getInnerPlugin(String name) {
        InnerPlugin innerPlugin = getPluginInstanceMap().get(name);
        if (innerPlugin == null) {
            throw new PluginNotFoundException(name);
        }
        return innerPlugin;
    }

    public PluginConfig getPluginConfig() {
        return pluginConfig;
    }

    private File createVersionFile(File file) {
        // copy original
        // add timestamp suffix
        String name = file.getName();
        int hasTimestamp = name.lastIndexOf("_");
        int i = name.lastIndexOf(".");
        String newName;
        if (hasTimestamp != -1) {
            newName = name.substring(0, hasTimestamp) + "_" + System.currentTimeMillis() + name.substring(i);
        } else {
            newName = name.substring(0, i) + "_" + System.currentTimeMillis() + name.substring(i);
        }
        File newFile = new File(file.getParentFile(), newName);
        try {
            Files.copy(file.toPath(), newFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PluginException("Copy file failed", e);
        }
        return newFile;
    }

    private PluginPackage createPluginPackage(File f, boolean builtIn) {
        PluginPackage pluginPackage = new PluginPackage(f, builtIn);
        URL url = pluginPackage.getUrl();
        Status status = new Status().setLevel(Status.Level.INFO).setType(Status.Type.PACKAGE_CREATED)
            .setMessage("create plugin package success").setOrigin(pluginPackage);
        pluginConfig.getPluginStatusManager().addStatus(status);
        try {
            List<Plugin> plugins =
                pluginConfig.getPluginResourceLoader().loadPlugins(pluginPackage.getClassLoader(), url);
            for (Plugin plugin : plugins) {
                // 创建检查实例，并放入插件包内
                new PluginInstance(plugin, pluginPackage);
            }
        } catch (Throwable t) {
            Loggers.PLUGIN.error("Failed to load plugin in: {}", url, t);
            Status errorStatus = new Status().setLevel(Status.Level.ERROR).setType(Status.Type.PACKAGE_CREATE_FAILED)
                .setMessage("create plugin package failed").setOrigin(pluginPackage);
            pluginConfig.getPluginStatusManager().addStatus(errorStatus);
        }
        return pluginPackage;
    }

    private void installPlugins(List<PluginInstance> pluginInstances) {
        // TODO 排序 PluginInstance name/chineseName/attributeVersion ? 是否渗透到业务
        Set<InnerPlugin> plugins = new HashSet<>();
        for (PluginInstance pluginInstance : pluginInstances) {
            String name = pluginInstance.getName();
            pluginInstanceMap.compute(name, (k, v) -> {
                if (v == null) {
                    v = new InnerPlugin(pluginConfig, pluginInstance);
                } else {
                    v.upgradePlugin(pluginInstance);
                }
                return v;
            });
            plugins.add(pluginInstanceMap.get(name));
        }

        // 统一安装最新版本
        for (InnerPlugin plugin : plugins) {
            plugin.install();
        }
    }

    private void uninstallPlugins(List<PluginInstance> pluginInstances) {
        for (PluginInstance pluginInstance : pluginInstances) {
            String name = pluginInstance.getName();
            InnerPlugin plugin = pluginInstanceMap.get(name);
            if (plugin != null) {
                plugin.uninstall(pluginInstance.getVersion());
            }
        }
    }

    private void enablePlugins(List<PluginInstance> pluginInstances) {
        for (PluginInstance pluginInstance : pluginInstances) {
            String name = pluginInstance.getName();
            InnerPlugin plugin = pluginInstanceMap.get(name);
            if (plugin != null) {
                plugin.enable(pluginInstance.getVersion());
            }
        }
    }

    private void disablePlugins(List<PluginInstance> pluginInstances) {
        for (PluginInstance pluginInstance : pluginInstances) {
            String name = pluginInstance.getName();
            InnerPlugin plugin = pluginInstanceMap.get(name);
            if (plugin != null) {
                plugin.disable(pluginInstance.getVersion());
            }
        }
    }

    private void logPluginInfo(Map<File, PluginPackage> pluginPackageMap) {
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("\n\n").append("==================== plugin list ====================").append('\n');
        for (Map.Entry<File, PluginPackage> entry : pluginPackageMap.entrySet()) {
            File f = entry.getKey();
            PluginPackage pluginPackage = entry.getValue();

            logBuilder.append("file: ").append("\n\t").append(f.getAbsolutePath()).append('\n');
            logBuilder.append("plugins: ").append("\n");
            for (PluginInstance instance : pluginPackage.getInstances()) {
                logBuilder.append('\t').append(instance.getPlugin().getClass().getName()).append('\n');
            }
            logBuilder.append("\n");
        }
        logBuilder.deleteCharAt(logBuilder.length() - 1).append("=====================================================")
            .append('\n');
        Loggers.PLUGIN.info(logBuilder.toString());
    }
}
