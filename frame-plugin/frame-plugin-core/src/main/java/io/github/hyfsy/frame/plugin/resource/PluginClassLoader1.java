
package io.github.hyfsy.frame.plugin.resource;

import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;

/**
 * 应用优先隔离
 */
class PluginClassLoader1 extends URLClassLoader {

    private final List<String> supportMask = new ArrayList<>();

    private final ClassLoader parent;

    public PluginClassLoader1(ClassLoader parent, URL... urls) {
        super(urls, null);
        this.parent = parent;
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
        try {
            if (support(name)) {
                return parent.loadClass(name);
            } else {
                return super.loadClass(name, resolve);
            }
        } catch (ClassNotFoundException e) {
            return super.loadClass(name, resolve);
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
