
package io.github.hyfsy.frame.plugin.resource;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

/**
 * 插件优先隔离
 */
class PluginClassLoader0 extends URLClassLoader {

    private final List<String> supportMask = new ArrayList<>();

    private final ClassLoader parent;

    public PluginClassLoader0(ClassLoader parent, URL... urls) {
        super(urls, null);
        this.parent = parent;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        try {
            return super.loadClass(name, resolve);
        } catch (ClassNotFoundException e) {
            if (support(name)) {
                return parent.loadClass(name);
            }
            throw e;
        }
    }

    private boolean support(String name) {
        for (String mask : supportMask) {
            if (name.startsWith(mask)) {
                return true;
            }
        }
        return false;
    }

    public void addSupportMask(String mask) {
        supportMask.add(mask);
    }
}
