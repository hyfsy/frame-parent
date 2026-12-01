
package io.github.hyfsy.frame.core.route.governance.config;

import static com.sun.nio.file.ExtendedWatchEventModifier.FILE_TREE;
import static java.nio.file.StandardWatchEventKinds.*;

import java.io.*;
import java.nio.file.*;
import java.nio.file.FileSystem;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import io.github.hyfsy.frame.core.route.Loggers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.ResourceLoaderAware;
import org.springframework.core.io.ResourceLoader;
import org.springframework.util.FileCopyUtils;
import org.springframework.util.ResourceUtils;

public class LocalFileConfigListener implements ConfigListener, ResourceLoaderAware, DisposableBean {

    private static final FileSystem FILESYSTEM = FileSystems.getDefault();

    private Executor executor = Executors.newCachedThreadPool();
    private final Map<String, FileWatcher> watchServiceMap = new ConcurrentHashMap<>();

    private ResourceLoader resourceLoader;

    @Override
    public void subscribe(String configId, ConfigCallback callback) {
        if (!support(configId)) {
            Loggers.ROUTE.warn("configId not supported: " + configId);
            return;
        }
        String filePath = configId.substring(ResourceUtils.FILE_URL_PREFIX.length());
        watchServiceMap.compute(configId, (k, v) -> {
            if (v == null) {
                v = new FileWatcher(filePath);
                executor.execute(v);
            }
            v.addCallback(callback);
            return v;
        });
    }

    @Override
    public void unsubscribe(String configId, ConfigCallback callback) {
        if (!support(configId)) {
            Loggers.ROUTE.warn("configId not supported: " + configId);
            return;
        }
        FileWatcher fileWatcher = watchServiceMap.get(configId);
        if (fileWatcher != null) {
            fileWatcher.removeCallback(callback);
            if (fileWatcher.needStop()) {
                stopWatcher(configId, fileWatcher);
            }
        }
    }

    @Override
    public boolean publish(String configId, String config) {
        if (!support(configId)) {
            Loggers.ROUTE.warn("configId not supported: " + configId);
            return true;
        }
        String filePath = configId.substring(ResourceUtils.FILE_URL_PREFIX.length());
        writeFile(filePath, config);
        return true;
    }

    @Override
    public String getConfig(String configId) {
        if (!support(configId)) {
            Loggers.ROUTE.warn("configId not supported: " + configId);
            return null;
        }

        String filePath = configId.substring(ResourceUtils.FILE_URL_PREFIX.length());
        return readFile(filePath);

        // if (!configId.contains(":")) {
        // configId = ResourceUtils.CLASSPATH_URL_PREFIX + configId;
        // }
        // Resource resource = resourceLoader.getResource(configId);
        // if (resource.exists()) {
        // try (Reader reader = new InputStreamReader(resource.getInputStream())) {
        // return FileCopyUtils.copyToString(reader);
        // } catch (IOException e) {
        // throw new IllegalStateException("read file failed");
        // }
        // }
        // return null;
    }

    @Override
    public void setResourceLoader(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    public Executor getExecutor() {
        return executor;
    }

    public void setExecutor(Executor executor) {
        this.executor = executor;
    }

    @Override
    public void destroy() throws Exception {
        watchServiceMap.forEach(this::stopWatcher);
    }

    private boolean support(String configId) {
        return configId.startsWith(ResourceUtils.FILE_URL_PREFIX);
    }

    private void stopWatcher(String configId, FileWatcher watcher) {
        watcher.stop();
        watchServiceMap.remove(configId);
    }

    private static void writeFile(String path, String content) {
        try {
            Writer writer = new FileWriter(path);
            FileCopyUtils.copy(content, writer);
        } catch (IOException e) {
            throw new IllegalStateException("write file failed");
        }
    }

    private static String readFile(String path) {
        try {
            Reader reader = new FileReader(path);
            return FileCopyUtils.copyToString(reader);
        } catch (FileNotFoundException ignored) {
            return null;
        } catch (IOException e) {
            throw new IllegalStateException("read file failed");
        }
    }

    private static class FileWatcher implements Runnable {

        private static final Logger LOG = LoggerFactory.getLogger(FileWatcher.class);

        private final Path watchFile;
        private final Path watchDirectory;
        private final WatchService watchService;
        private final Set<ConfigCallback> callbacks = new CopyOnWriteArraySet<>();

        private volatile boolean stopped = false;
        private volatile Thread self;

        public FileWatcher(String filePath) {
            this.watchFile = Paths.get(filePath);
            this.watchDirectory = this.watchFile.getParent(); // 仅能监视目录
            try {
                this.watchService = FILESYSTEM.newWatchService();
                watchDirectory.register(watchService,
                    new WatchEvent.Kind<?>[] {ENTRY_CREATE, ENTRY_MODIFY, ENTRY_DELETE}, FILE_TREE);
            } catch (IOException e) {
                throw new IllegalStateException("subscribe failed: " + watchDirectory, e);
            }
        }

        @Override
        public void run() {
            this.self = Thread.currentThread();
            while (!stopped) {
                try {
                    WatchKey watchKey = watchService.take();
                    List<WatchEvent<?>> watchEvents = watchKey.pollEvents();
                    watchKey.reset();

                    if (watchEvents.isEmpty()) {
                        continue;
                    }

                    for (WatchEvent<?> event : watchEvents) {
                        WatchEvent.Kind<?> kind = event.kind();
                        String childPath = event.context().toString();
                        if (watchFile.equals(this.watchDirectory.resolve(childPath))) {
                            if (ENTRY_CREATE.equals(kind)) {
                                notifyCallbacks(getFileContent());
                            } else if (ENTRY_MODIFY.equals(kind)) {
                                notifyCallbacks(getFileContent());
                            } else if (ENTRY_DELETE.equals(kind)) {
                                notifyCallbacks(null);
                            }
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.interrupted();
                } catch (Exception e) {
                    LOG.error("watch file process failed", e);
                }
            }
        }

        private String getFileContent() {
            return LocalFileConfigListener.readFile(watchFile.toFile().getAbsolutePath());
        }

        public void stop() {
            if (this.stopped) {
                return;
            }
            this.stopped = true;
            if (this.self != null) {
                this.self.interrupt();
            }
            try {
                watchService.close();
            } catch (IOException ignored) {
            }
        }

        private void notifyCallbacks(String config) {
            for (ConfigCallback callback : callbacks) {
                try {
                    callback.onConfigChanged(config);
                } catch (Exception e) {
                    Loggers.ROUTE.error("onConfigChanged failed, callback: {}, config: {}", callback.getClass().getName(), config);
                }
            }
        }

        public void addCallback(ConfigCallback callback) {
            callbacks.add(callback);
        }

        public void removeCallback(ConfigCallback callback) {
            callbacks.remove(callback);
        }

        public boolean needStop() {
            return callbacks.isEmpty();
        }
    }
}
