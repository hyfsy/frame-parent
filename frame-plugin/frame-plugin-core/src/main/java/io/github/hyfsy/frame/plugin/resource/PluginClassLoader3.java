
package io.github.hyfsy.frame.plugin.resource;

import java.net.URL;
import java.net.URLClassLoader;

/**
 * 应用优先
 */
class PluginClassLoader3 extends URLClassLoader {

    private final ClassLoader parent;

    public PluginClassLoader3(ClassLoader parent, URL... urls) {
        super(urls, null);
        this.parent = parent;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        try {
            return parent.loadClass(name);
        } catch (ClassNotFoundException e) {
            return super.loadClass(name, resolve);
        }
    }
}
