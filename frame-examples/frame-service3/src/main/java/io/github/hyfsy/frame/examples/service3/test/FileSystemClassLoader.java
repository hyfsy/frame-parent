
package io.github.hyfsy.frame.examples.service3.test;

import java.io.File;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;

public class FileSystemClassLoader extends URLClassLoader {

    public FileSystemClassLoader(String... dirs) {
        super(parseUrls(dirs));
    }

    public FileSystemClassLoader(ClassLoader parent, String... dirs) {
        super(parseUrls(dirs), parent);
    }

    @Override
    public void addURL(URL url) {
        super.addURL(url);
    }

    @Override
    protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {

        Class<?> loadedClass = findLoadedClass(name);
        if (loadedClass != null) {
            return loadedClass;
        }

        try {
            Class<?> clazz = findClass(name);
            if (clazz != null) {
                return clazz;
            }
        } catch (ClassNotFoundException e) {
        }

        return super.loadClass(name, resolve);
    }

    private static URL[] parseUrls(String... urls) {
        if (urls == null) {
            return new URL[0];
        }
        URL[] us = new URL[urls.length];
        for (int i = 0; i < urls.length; i++) {
            try {
                String url = urls[i];
                if (!url.startsWith("file://")) {
                    url = "file://" + url;
                }
                if (!url.endsWith(File.separator)) {
                    url = url + File.separator;
                }
                us[i] = new URL("file://" + url);
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }
        return us;
    }
}
