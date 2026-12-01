
package io.github.hyfsy.frame.plugin.inner;

import io.github.hyfsy.frame.plugin.control.PluginControlThreadLocal;
import io.github.hyfsy.frame.plugin.resource.PluginInstance;
import io.github.hyfsy.frame.plugin.*;
import io.github.hyfsy.frame.plugin.api.Plugin;

import java.util.Map;

/**
 * 一个插件，多个类型的异常情况不考虑
 */
public class InnerControl {

    private final PluginConfig pluginConfig;

    public InnerControl(PluginConfig pluginConfig) {
        this.pluginConfig = pluginConfig;
    }

    public void install(PluginControl<Plugin> c, InnerPlugin innerPlugin) {
        wrapWithContext(innerPlugin, () -> {

            PluginInstance p = innerPlugin.getCurrentPlugin();

            if (c == null || p == null) {
                return;
            }

            if (p.getInstalled()) {
                return;
            }

            try {
                addInfoStatus(Status.Type.START_INSTALL, "start install plugin [" + p.getName() + "]", c, p);
                Map<String, Object> attributes = p.getAttributes(false);
                c.install(p.getPlugin(), attributes);
                p.setAttributes(attributes);
                p.setInstall();
                p.resetException();
                addInfoStatus(Status.Type.INSTALLED, "install plugin [" + p.getName() + "] success", c, p);
            } catch (Throwable e) {
                p.setException(e);
                addErrorStatus(Status.Type.INSTALL_FAILED, "install plugin [" + p.getName() + "] failed", c, p, e);
                return;
            }

            if (!p.getInstalled()) {
                return;
            }

            if (!p.isActive()) {
                return;
            }

            // 自动启用
            enable(c, innerPlugin);

        });
    }

    public void uninstall(PluginControl<Plugin> c, InnerPlugin innerPlugin) {
        wrapWithContext(innerPlugin, () -> {

            PluginInstance p = innerPlugin.getCurrentPlugin();

            if (c == null || p == null) {
                return;
            }

            if (!p.getInstalled()) {
                return;
            }

            // 先禁用
            disable(c, innerPlugin);

            if (p.getEnabled()) {
                return;
            }

            try {
                addInfoStatus(Status.Type.START_UNINSTALL, "start uninstall plugin [" + p.getName() + "]", c, p);
                Map<String, Object> attributes = p.getAttributes(false);
                c.uninstall(p.getPlugin(), attributes);
                p.setAttributes(attributes);
                p.setUninstall();
                p.resetException();
                addInfoStatus(Status.Type.UNINSTALLED, "uninstall plugin [" + p.getName() + "] success", c, p);
            } catch (Exception e) {
                p.setException(e);
                addErrorStatus(Status.Type.UNINSTALL_FAILED, "uninstall plugin [" + p.getName() + "] failed", c, p,
                    e);
            }

        });
    }

    public void enable(PluginControl<Plugin> c, InnerPlugin innerPlugin) {
        wrapWithContext(innerPlugin, () -> {

            PluginInstance p = innerPlugin.getCurrentPlugin();

            if (c == null || p == null) {
                return;
            }

            if (p.getInstalled() && !p.getEnabled()) {
                try {
                    addInfoStatus(Status.Type.START_ENABLE, "start enable plugin [" + p.getName() + "]", c, p);
                    c.enable(p.getPlugin());
                    p.setEnable();
                    p.resetException();
                    addInfoStatus(Status.Type.ENABLED, "enable plugin [" + p.getName() + "] success", c, p);
                } catch (Exception e) {
                    p.setException(e);
                    addErrorStatus(Status.Type.ENABLE_FAILED, "enable plugin [" + p.getName() + "] failed", c, p,
                        e);
                }
            }

        });
    }

    public void disable(PluginControl<Plugin> c, InnerPlugin innerPlugin) {
        wrapWithContext(innerPlugin, () -> {

            PluginInstance p = innerPlugin.getCurrentPlugin();

            if (c == null || p == null) {
                return;
            }

            if (p.getInstalled() && p.getEnabled()) {
                try {
                    addInfoStatus(Status.Type.START_DISABLE, "start disable plugin [" + p.getName() + "]", c, p);
                    c.disable(p.getPlugin());
                    p.setDisable();
                    p.resetException();
                    addInfoStatus(Status.Type.DISABLED, "disable plugin [" + p.getName() + "] success", c, p);
                } catch (Exception e) {
                    p.setException(e);
                    addErrorStatus(Status.Type.DISABLE_FAILED, "disable plugin [" + p.getName() + "] failed", c, p,
                        e);
                }
            }

        });
    }

    private void addInfoStatus(String type, String message, PluginControl<Plugin> control, PluginInfo pluginInfo) {
        Status status = new Status();
        status.setLevel(Status.Level.INFO);
        status.setType(type);
        status.setMessage(message);
        status.setPluginInfo(pluginInfo);
        status.setOrigin(control);
        pluginConfig.getPluginStatusManager().addStatus(status);
    }

    private void addErrorStatus(String type, String message, PluginControl<Plugin> control, PluginInfo pluginInfo,
        Throwable t) {
        Status status = new Status();
        status.setLevel(Status.Level.ERROR);
        status.setType(type);
        status.setMessage(message);
        status.setPluginInfo(pluginInfo);
        status.setOrigin(control);
        status.setException(t);
        pluginConfig.getPluginStatusManager().addStatus(status);
    }

    private void wrapWithContext(InnerPlugin innerPlugin, Runnable runnable) {
        PluginControlThreadLocal.set(innerPlugin);
        try {
            runnable.run();
        } finally {
            PluginControlThreadLocal.remove();
        }
    }
}
