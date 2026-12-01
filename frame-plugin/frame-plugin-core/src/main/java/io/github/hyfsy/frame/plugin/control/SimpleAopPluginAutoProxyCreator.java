
package io.github.hyfsy.frame.plugin.control;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.aop.TargetSource;
import org.springframework.aop.framework.autoproxy.AbstractAutoProxyCreator;
import org.springframework.beans.BeansException;
import org.springframework.core.Ordered;
import org.springframework.core.io.support.SpringFactoriesLoader;

import io.github.hyfsy.frame.common.spi.SpiLoader;
import io.github.hyfsy.frame.plugin.api.Plugin;
import io.github.hyfsy.frame.plugin.api.spring.SimpleAopPlugin;

/**
 * TODO 先简单写一些，完成功能，后续优化
 * <p>
 * 急切包装一个proxy，插件再添加就有点完了，业务已经都引用了未代理的对象
 */
public class SimpleAopPluginAutoProxyCreator extends AbstractAutoProxyCreator {

    private final Set<String> proxyClassNames = new HashSet<>();

    public SimpleAopPluginAutoProxyCreator() {
        setProxyTargetClass(true);
        setOrder(Ordered.LOWEST_PRECEDENCE);
        loadProxyClassNames();
    }

    private void loadProxyClassNames() {
        List<Plugin> plugins = new ArrayList<>();
        try {
            plugins.addAll(SpiLoader.load(Plugin.class, getClass().getClassLoader()));
        } catch (Exception ignored) {
            // throw new RuntimeException(e);
        }
        try {
            plugins.addAll(SpringFactoriesLoader.loadFactories(Plugin.class, getClass().getClassLoader()));
        } catch (Exception ignored) {
            // throw new RuntimeException(e);
        }
        for (Plugin plugin : plugins) {
            if (plugin instanceof SimpleAopPlugin) {
                SimpleAopPlugin simpleAopPlugin = (SimpleAopPlugin)plugin;
                List<SimpleAopPlugin.Interceptor> interceptors = simpleAopPlugin.interceptors();
                if (interceptors == null) {
                    continue;
                }
                for (SimpleAopPlugin.Interceptor interceptor : interceptors) {
                    SimpleAopPlugin.Condition annotation =
                        interceptor.getClass().getAnnotation(SimpleAopPlugin.Condition.class);
                    if (annotation == null) {
                        continue;
                    }

                    getProxyClassNames().add(annotation.Class());
                }

            }
        }
    }

    @Override
    protected Object[] getAdvicesAndAdvisorsForBean(Class<?> beanClass, String beanName,
        TargetSource customTargetSource) throws BeansException {
        if (getProxyClassNames().contains(beanClass.getName())) {
            return PROXY_WITHOUT_ADDITIONAL_INTERCEPTORS;
        }
        return DO_NOT_PROXY;
    }

    private Set<String> getProxyClassNames() {
        return proxyClassNames;
    }

}
