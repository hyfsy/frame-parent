
package io.github.hyfsy.frame.plugin.spring;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringApplicationRunListener;
import org.springframework.boot.context.properties.bind.Bindable;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.SpringFactoriesLoader;
import org.springframework.util.ReflectionUtils;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginUtil;
import io.github.hyfsy.frame.plugin.config.PluginProperties;

/**
 * 插件包添加到应用类加载器，不推荐，会有诸多限制，如不支持动态加载spring组件等
 */
public class SpringPluginSupport implements SpringApplicationRunListener {

    private static final AtomicBoolean PREPARED = new AtomicBoolean(false);

    public SpringPluginSupport(SpringApplication application, String[] args) {

    }

    @Override
    public void starting() {

    }

    @Override
    public void environmentPrepared(ConfigurableEnvironment environment) {}

    @Override
    public void contextPrepared(ConfigurableApplicationContext context) {
        ConfigurableEnvironment environment = context.getEnvironment();
        PropertySource<?> bootstrap = environment.getPropertySources().get("bootstrap");
        if (bootstrap != null) {
            return;
        }
        // only once prepare
        if (!PREPARED.compareAndSet(false, true)) {
            return;
        }

        PluginProperties properties = new PluginProperties();
        Binder.get(environment).bind(FrameConstants.PROPERTY_PREFIX + ".plugin", Bindable.ofInstance(properties));
        if (!properties.isEnabled()) {
            return;
        }

        if (!properties.isAppendToAppClassLoaderSearch()) {
            return;
        }

        String pluginDir = properties.getLoadDir();
        ClassLoader cl = getClass().getClassLoader();
        if (!(cl instanceof URLClassLoader)) {
            Loggers.PLUGIN.warn("Can't load plugin files with a non URLClassLoader: {}", cl.getClass().getName());
            return;
        }

        URLClassLoader classLoader = (URLClassLoader)cl;
        Method addURLMethod = ReflectionUtils.findMethod(URLClassLoader.class, "addURL", URL.class);
        addURLMethod.setAccessible(true);

        List<File> pluginFiles = PluginUtil.getPluginFiles(new File(pluginDir));

        Loggers.PLUGIN.info("ClassLoader [{}] load plugin files: {}", cl.getClass().getName(), pluginFiles);

        for (File pluginFile : pluginFiles) {
            File tempFile = PluginUtil.createTempFile(pluginFile);
            try {
                ReflectionUtils.invokeMethod(addURLMethod, classLoader, tempFile.toURI().toURL());
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Illegal file path url: " + pluginFile.getAbsolutePath(), e);
            }
        }

        // 缓存清理
        Field cacheField = ReflectionUtils.findField(SpringFactoriesLoader.class, "cache");
        cacheField.setAccessible(true);
        ((Map)ReflectionUtils.getField(cacheField, null)).clear();
    }

    @Override
    public void contextLoaded(ConfigurableApplicationContext context) {

    }

    @Override
    public void started(ConfigurableApplicationContext context) {

    }

    @Override
    public void running(ConfigurableApplicationContext context) {

    }

    @Override
    public void failed(ConfigurableApplicationContext context, Throwable exception) {

    }
}
