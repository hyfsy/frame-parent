
package io.github.hyfsy.frame.plugin.resource;

import java.io.*;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginException;
import io.github.hyfsy.frame.plugin.PluginUtil;
import io.github.hyfsy.frame.plugin.api.Plugin;

public class PluginPackage {

    private static final String PROPERTIES_FILE_NAME = "frame-plugin.config";

    private final URL url;
    private final URL tempUrl; // 仅用于类加载
    private final boolean builtIn;
    private final String version;
    private final String md5;
    private final Map<String, Object> attributes;
    private final List<PluginInstance> instances = new ArrayList<>();
    private ClassLoader classLoader;
    private PluginSetting pluginSetting = new PluginSetting() {};

    private static final AtomicInteger packageVersionGenerator = new AtomicInteger(1);
    private final AtomicInteger pluginInstanceVersionGenerator = new AtomicInteger(0);

    public PluginPackage(File f, boolean builtIn) {
        this.url = file2Url(f);
        this.tempUrl = file2Url(PluginUtil.createTempFile(f));
        this.builtIn = builtIn;
        this.version = createPackageVersion();
        this.md5 = calcMd5(url);
        this.attributes = parseProperties();
    }

    public URL getUrl() {
        return url;
    }

    public boolean isBuiltIn() {
        return builtIn;
    }

    public String getVersion() {
        return version;
    }

    public String getMd5() {
        return md5;
    }

    public Map<String, Object> getAttributes() {
        return attributes;
    }

    public void addPluginInstance(PluginInstance pluginInstance) {
        instances.add(pluginInstance);
    }

    public List<PluginInstance> getInstances() {
        return instances;
    }

    public void destroy() {

        if (classLoader != null && classLoader instanceof Closeable) {
            try {
                ((Closeable)classLoader).close();
            } catch (IOException e) {
                Loggers.PLUGIN.error("classLoader close failed, url: {}", url, e);
            }
        }

        if (!builtIn) {
            // 删除jar包
            if (tempUrl.toString().startsWith("file:")) {
                try {
                    Files.delete(new File(tempUrl.getFile()).toPath());
                } catch (IOException e) {
                    // ServiceLoader 调用 Class.forName 导致jar包锁定，无法删除，后续可考虑修改为 ClassLoader.loadClass
                    Loggers.PLUGIN.debug("Delete plugin jar failed, url: {}", tempUrl, e);
                }
            }
        }
    }

    public ClassLoader getClassLoader() {
        if (classLoader == null) {
            ClassLoader baseClassLoader = getClass().getClassLoader();
            classLoader = createPluginClassLoader(baseClassLoader, tempUrl);
        }
        return classLoader;
    }

    private String createPackageVersion() {
        return packageVersionGenerator.getAndIncrement() + ".0.0";
    }

    String createPluginVersion() {
        return version + "." + pluginInstanceVersionGenerator.incrementAndGet();
    }

    private URL file2Url(File file) {
        try {
            return file.toURI().toURL();
        } catch (MalformedURLException e) {
            throw new PluginException("File url illegal: " + file.getAbsolutePath());
        }
    }

    private String calcMd5(URL url) {
        String path = url.toString();
        if (path.startsWith("file:") && path.endsWith(".jar")) {
            return md5File(new File(url.getFile()));
        }
        throw new UnsupportedOperationException("md5 calc not support: " + url);
    }

    private String md5File(File file) {
        try (FileInputStream is = new FileInputStream(file)) {
            // getMd5Digest
            MessageDigest digest;
            try {
                digest = MessageDigest.getInstance("MD5");
            } catch (final NoSuchAlgorithmException e) {
                throw new IllegalArgumentException(e);
            }

            // updateDigest
            int bufferLength = 1024;
            final byte[] buffer = new byte[bufferLength];
            int read = is.read(buffer, 0, bufferLength);
            while (read > -1) {
                digest.update(buffer, 0, read);
                read = is.read(buffer, 0, bufferLength);
            }
            byte[] data = digest.digest();

            // encodeHexString
            final int l = data.length;
            final char[] out = new char[l << 1];
            char[] DIGITS_LOWER = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};
            for (int i = 0, j = 0; i < l; i++) {
                out[j++] = DIGITS_LOWER[(0xF0 & data[i]) >>> 4];
                out[j++] = DIGITS_LOWER[0x0F & data[i]];
            }
            return new String(out);
        } catch (IOException e) {
            Loggers.PLUGIN.warn("calc md5 failed", e);
        }
        return "";
    }

    private Map<String, Object> parseProperties() {
        Map<String, Object> attributes = new HashMap<>();
        try (ThrowawayClassLoader cl = new ThrowawayClassLoader(url)) {
            InputStream is = cl.getResourceAsStream(PROPERTIES_FILE_NAME);
            if (is != null) {
                try (Reader reader = new InputStreamReader(is, StandardCharsets.UTF_8)) {
                    Properties properties = new Properties();
                    properties.load(reader);
                    for (Map.Entry<Object, Object> entry : properties.entrySet()) {
                        attributes.put(String.valueOf(entry.getKey()), entry.getValue());
                    }
                }
            } else {
                Loggers.PLUGIN.warn("Plugin metadata file [{}] not exist in file: {}", PROPERTIES_FILE_NAME, url);
            }
        } catch (IOException e) {
            Loggers.PLUGIN.warn("Failed to parse {} in file: {}", PROPERTIES_FILE_NAME, url, e);
        }
        return attributes;
    }

    private ClassLoader createPluginClassLoader(ClassLoader parent, URL url) {
        PluginSetting.ClassLoaderType classLoaderType = pluginSetting.classLoaderType();
        switch (classLoaderType) {
            case C0:
                PluginClassLoader0 pluginClassLoader0 = new PluginClassLoader0(parent, url);
                pluginClassLoader0.addSupportMask(Plugin.class.getPackage().getName());
                return pluginClassLoader0;
            case C1:
                PluginClassLoader1 pluginClassLoader1 = new PluginClassLoader1(parent, url);
                pluginClassLoader1.addSupportMask(Plugin.class.getPackage().getName());
                return pluginClassLoader1;
            case C2:
                return new PluginClassLoader2(parent, url);
            case C3:
                return new PluginClassLoader3(parent, url);
            default:
                throw new IllegalStateException("Can't happen");
        }
    }

    public String toString() {
        return "[v:" + version + "][b:" + builtIn + "][p:" + url + "][m:" + attributes + "]";
    }
}
