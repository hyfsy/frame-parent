
package io.github.hyfsy.frame.plugin.config.api;

import io.github.hyfsy.frame.plugin.*;
import io.github.hyfsy.frame.plugin.inner.InnerPlugin;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@Validated
public class PluginService {

    private final PluginManager pluginManager;

    public PluginService(PluginManager pluginManager) {
        this.pluginManager = pluginManager;
    }

    public List<PluginPackageDTO> getPluginPackages() {
        return pluginManager.getPluginPackageMap().values().stream().map(PluginServiceConverter::convert)
            .collect(Collectors.toList());
    }

    public List<PluginInstanceDTO> getPlugins() {
        return pluginManager.getPluginInstanceMap().values().stream()
            .map(plugin -> PluginServiceConverter.convert(plugin.getCurrentPlugin(), plugin.getHistory()))
            .collect(Collectors.toList());
    }

    public PluginInstanceDTO getPlugin(@NotBlank String pluginName) {
        InnerPlugin plugin = pluginManager.getPluginInstanceMap().get(pluginName);
        if (plugin == null) {
            throw new PluginNotFoundException(pluginName);
        }
        return PluginServiceConverter.convert(plugin.getCurrentPlugin(), plugin.getHistory());
    }

    public void loadPlugins(@NotNull MultipartFile file) {
        String fileName = file.getOriginalFilename();
        if (fileName == null) {
            throw new PluginException("fileName is empty");
        }
        try (InputStream is = file.getInputStream()) {
            File tempFile = PluginUtil.createTempFile();
            Files.copy(is, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            PluginUtil.checkException(pluginManager.installPlugins(tempFile));
        } catch (IOException e) {
            throw new PluginException("Create temp file failed", e);
        }
    }

    public void reloadPlugin(@NotBlank String path) {
        PluginUtil.checkException(pluginManager.reloadPlugin(getFile(path)));
    }

    public void rollbackPlugin(@NotBlank String name, String version) {
        if (version == null) {
            PluginUtil.checkException(pluginManager.rollbackPlugin(name));
        } else {
            PluginUtil.checkException(pluginManager.rollbackPlugin(name, version));
        }
    }

    public void unloadPlugin(@NotBlank String name) {
        PluginUtil.checkException(pluginManager.uninstallPlugin(name));
    }

    public void unloadPlugins(@NotBlank String path) {
        PluginUtil.checkException(pluginManager.uninstallPlugins(getFile(path)));
    }

    public void enablePlugin(@NotBlank String name) {
        PluginUtil.checkException(pluginManager.enablePlugin(name));
    }

    public void enablePlugins(@NotBlank String path) {
        PluginUtil.checkException(pluginManager.enablePlugins(getFile(path)));
    }

    public void disablePlugin(@NotBlank String name) {
        PluginUtil.checkException(pluginManager.disablePlugin(name));
    }

    public void disablePlugins(@NotBlank String path) {
        PluginUtil.checkException(pluginManager.disablePlugins(getFile(path)));
    }

    // public void enablePackage(@NotBlank String name) {
    //     PluginPackageResult result = pluginManager.enablePackage(name);
    //     PluginUtil.checkException(result.getPlugins());
    // }
    //
    // public void disablePackage(@NotBlank String name) {
    //     PluginPackageResult result = pluginManager.disablePackage(name);
    //     PluginUtil.checkException(result.getPlugins());
    // }

    private File getFile(String path) {
        try {
            String filePath = new URL(path).getFile();
            return new File(filePath);
        } catch (MalformedURLException e) {
            throw new PluginException("Illegal path: " + path);
        }
    }
}
