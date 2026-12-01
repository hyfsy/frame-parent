
package io.github.hyfsy.frame.plugin.resource;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * 插件优先
 */
class PluginClassLoader2 extends URLClassLoader {

    private final ClassLoader parent;

    public PluginClassLoader2(ClassLoader parent, URL... urls) {
        super(urls, null);
        this.parent = parent;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        try {
            return super.loadClass(name, resolve);
        } catch (ClassNotFoundException e) {
            return parent.loadClass(name);
        }
    }
}
