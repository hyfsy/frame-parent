
package io.github.hyfsy.frame.plugin.demo.traditional.app;

import io.github.hyfsy.frame.plugin.PluginManager;
import io.github.hyfsy.frame.plugin.config.PluginProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.annotation.PreDestroy;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 插件目录监控器
 * 监控指定插件目录中的JAR文件变化，动态安装和卸载插件
 * 支持递归监控子目录
 */
public class PluginDirWatcher implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PluginDirWatcher.class);

    private static final String JAR_EXTENSION = ".jar";
    private static final long DEBOUNCE_DELAY_MS = 1000; // 防抖延迟时间
    private static final int STABLE_WAIT_TIME_MS = 500; // 文件稳定等待时间

    @Autowired(required = false)
    private PluginProperties pluginProperties;

    @Autowired(required = false)
    private PluginManager pluginManager;

    @Autowired(required = false)
    private List<RequestMappingHandlerMapping> requestMappingHandlerMappings;

    private WatchService watchService;
    private final Map<WatchKey, Path> watchKeys = new ConcurrentHashMap<>();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private ExecutorService executorService;
    private Path pluginDirPath;
    private final Map<Path, Timer> debounceTimers = new ConcurrentHashMap<>();
    private final Map<Path, Long> fileTimestamps = new ConcurrentHashMap<>();

    @Override
    public void run(String... args) {
        if (pluginProperties == null) {
            log.info("PluginProperties not configured, PluginDirWatcher disabled");
            return;
        }
        if (!pluginProperties.isEnabled()) {
            log.info("Plugin system disabled, PluginDirWatcher not started");
            return;
        }
        if (pluginManager == null) {
            log.warn("PluginManager not available, PluginDirWatcher cannot start");
            return;
        }

        try {
            initializeWatcher();
        } catch (Exception e) {
            log.error("Failed to initialize PluginDirWatcher", e);
        }
    }

    /**
     * 初始化目录监控器
     */
    private void initializeWatcher() throws IOException {
        String loadDir = pluginProperties.getLoadDir();
        pluginDirPath = Paths.get(loadDir).toAbsolutePath();

        // 确保插件目录存在
        File pluginDir = pluginDirPath.toFile();
        if (!pluginDir.exists()) {
            if (pluginDir.mkdirs()) {
                log.info("Created plugin directory: {}", pluginDirPath);
            } else {
                log.error("Failed to create plugin directory: {}", pluginDirPath);
                return;
            }
        }

        // 初始化WatchService
        watchService = FileSystems.getDefault().newWatchService();

        // 递归注册目录监控事件（包含子目录）
        registerDirectory(pluginDirPath);

        // 启动监控线程
        startWatching();

        log.info("PluginDirWatcher started, monitoring directory: {} (including subdirectories)", pluginDirPath);
    }

    /**
     * 递归注册目录及其子目录进行监控
     */
    private void registerDirectory(Path dir) throws IOException {
        // 注册当前目录
        WatchKey key = dir.register(
                watchService,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_DELETE,
                StandardWatchEventKinds.ENTRY_MODIFY
        );

        // 存储WatchKey与目录的映射
        watchKeys.put(key, dir);

        // 遍历子目录并注册
        File[] subDirs = dir.toFile().listFiles(File::isDirectory);
        if (subDirs != null) {
            for (File subDir : subDirs) {
                Path subDirPath = subDir.toPath();
                log.debug("Registering subdirectory for monitoring: {}", subDirPath);
                registerDirectory(subDirPath);
            }
        }
    }

    /**
     * 启动监控线程
     */
    private void startWatching() {
        running.set(true);
        executorService = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "PluginDirWatcher");
            t.setDaemon(true);
            return t;
        });

        executorService.submit(this::watchLoop);
    }

    /**
     * 监控循环
     */
    private void watchLoop() {
        while (running.get()) {
            try {
                WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
                if (key == null) {
                    continue;
                }

                // 获取触发事件的目录路径
                Path dirPath = watchKeys.get(key);
                if (dirPath == null) {
                    log.warn("Unknown WatchKey received, ignoring");
                    key.reset();
                    continue;
                }

                for (WatchEvent<?> event : key.pollEvents()) {
                    // 构建完整路径
                    Path fullPath = dirPath.resolve((Path) event.context());
                    // 创建包装事件，包含完整路径
                    WatchEvent<Path> wrappedEvent = new WatchEvent<Path>() {
                        @Override
                        public Kind<Path> kind() {
                            return (Kind<Path>) event.kind();
                        }

                        @Override
                        public int count() {
                            return event.count();
                        }

                        @Override
                        public Path context() {
                            return fullPath;
                        }
                    };
                    handleWatchEvent(wrappedEvent, dirPath);
                }

                boolean valid = key.reset();
                if (!valid) {
                    watchKeys.remove(key);
                    log.warn("WatchKey for {} no longer valid, unregistered. Active keys: {}", dirPath, watchKeys.size());
                    if (watchKeys.isEmpty()) {
                        log.error("All WatchKeys invalid, stopping watcher");
                        running.set(false);
                        break;
                    }
                }
            } catch (ClosedWatchServiceException e) {
                log.info("WatchService closed, stopping watcher");
                running.set(false);
                break;
            } catch (InterruptedException e) {
                log.info("Watcher interrupted");
                Thread.currentThread().interrupt();
                running.set(false);
                break;
            } catch (Exception e) {
                log.error("Error in watch loop", e);
            }
        }

        cleanupDebounceTimers();
        log.info("PluginDirWatcher stopped");
    }

    /**
     * 处理WatchService事件
     */
    private void handleWatchEvent(WatchEvent<Path> event, Path dirPath) {
        WatchEvent.Kind<?> kind = event.kind();

        if (kind == StandardWatchEventKinds.OVERFLOW) {
            log.warn("WatchService event overflow, some events may have been missed");
            return;
        }

        Path fullPath = event.context();

        // 对于文件事件，只处理JAR文件
        // 对于目录创建事件，需要处理以注册新目录
        if (Files.isDirectory(fullPath)) {
            // 处理目录事件
            if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                try {
                    registerDirectory(fullPath);
                    log.info("New subdirectory created and registered for monitoring: {}", fullPath);
                } catch (IOException e) {
                    log.error("Failed to register new subdirectory: {}", fullPath, e);
                }
            } else if (kind == StandardWatchEventKinds.ENTRY_DELETE) {
                log.info("Subdirectory deleted: {}", fullPath);
                // 清理该目录下的文件状态
                cleanupDirectoryState(fullPath);
            }
            return;
        }

        // 只处理JAR文件
        if (!fullPath.toString().toLowerCase().endsWith(JAR_EXTENSION)) {
            return;
        }

        log.debug("Detected file event: {} for file: {}", kind.name(), fullPath);

        switch (kind.name()) {
            case "ENTRY_CREATE":
            case "ENTRY_MODIFY":
                handleFileAddedOrModified(fullPath);
                break;
            case "ENTRY_DELETE":
                handleFileDeleted(fullPath);
                break;
            default:
                log.debug("Unhandled event kind: {}", kind.name());
        }
    }

    /**
     * 清理目录状态（当目录被删除时）
     */
    private void cleanupDirectoryState(Path dirPath) {
        Iterator<Map.Entry<Path, Timer>> timerIter = debounceTimers.entrySet().iterator();
        while (timerIter.hasNext()) {
            Map.Entry<Path, Timer> entry = timerIter.next();
            if (entry.getKey().startsWith(dirPath)) {
                entry.getValue().cancel();
                timerIter.remove();
            }
        }

        Iterator<Map.Entry<Path, Long>> timestampIter = fileTimestamps.entrySet().iterator();
        while (timestampIter.hasNext()) {
            Map.Entry<Path, Long> entry = timestampIter.next();
            if (entry.getKey().startsWith(dirPath)) {
                timestampIter.remove();
            }
        }

        log.debug("Cleaned up state for deleted directory: {}", dirPath);
    }

    /**
     * 处理文件添加或修改事件（带防抖）
     */
    private void handleFileAddedOrModified(Path filePath) {
        // 取消之前的定时器
        Timer existingTimer = debounceTimers.remove(filePath);
        if (existingTimer != null) {
            existingTimer.cancel();
        }

        // 创建新的防抖定时器
        Timer timer = new Timer("PluginInstallTimer-" + filePath.getFileName(), true);
        debounceTimers.put(filePath, timer);

        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                debounceTimers.remove(filePath);
                try {
                    // 等待文件稳定（确保文件写入完成）
                    waitForFileStable(filePath);

                    File file = filePath.toFile();
                    if (!file.exists()) {
                        log.debug("File no longer exists after debounce: {}", filePath);
                        return;
                    }

                    // 检查文件是否被修改过
                    Long lastTimestamp = fileTimestamps.get(filePath);
                    long currentTimestamp = file.lastModified();

                    if (lastTimestamp == null || currentTimestamp != lastTimestamp) {
                        log.info("Installing/reloading plugin from: {}", filePath);
                        pluginManager.reloadPlugin(file);
                        fileTimestamps.put(filePath, currentTimestamp);
                        log.info("Plugin installed/reloaded successfully: {}", filePath.getFileName());
                    } else {
                        log.debug("File timestamp unchanged, skipping: {}", filePath);
                    }
                } catch (Exception e) {
                    log.error("Failed to install plugin from: {}", filePath, e);
                }
            }
        }, DEBOUNCE_DELAY_MS);
    }

    /**
     * 处理文件删除事件
     */
    private void handleFileDeleted(Path filePath) {
        // 取消可能存在的防抖定时器
        Timer existingTimer = debounceTimers.remove(filePath);
        if (existingTimer != null) {
            existingTimer.cancel();
        }

        fileTimestamps.remove(filePath);

        try {
            File file = filePath.toFile();
            log.info("Uninstalling plugin from deleted file: {}", filePath);
            pluginManager.uninstallPlugins(file);
            log.info("Plugin uninstalled successfully: {}", filePath.getFileName());
        } catch (Exception e) {
            log.error("Failed to uninstall plugin from: {}", filePath, e);
        }
    }

    /**
     * 等待文件稳定（确保文件写入完成）
     */
    private void waitForFileStable(Path filePath) throws InterruptedException {
        File file = filePath.toFile();
        if (!file.exists()) {
            return;
        }

        long lastModified = file.lastModified();
        int stableCount = 0;
        int maxStableChecks = 5; // 最多检查5次

        while (stableCount < maxStableChecks) {
            Thread.sleep(STABLE_WAIT_TIME_MS);
            long currentModified = file.lastModified();

            if (currentModified == lastModified) {
                stableCount++;
            } else {
                stableCount = 0;
                lastModified = currentModified;
            }
        }
    }

    /**
     * 清理所有防抖定时器
     */
    private void cleanupDebounceTimers() {
        for (Timer timer : debounceTimers.values()) {
            timer.cancel();
        }
        debounceTimers.clear();
    }

    /**
     * 停止监控器
     */
    @PreDestroy
    public void stop() {
        running.set(false);

        // 停止线程池
        if (executorService != null) {
            executorService.shutdownNow();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    log.warn("ExecutorService did not terminate in time");
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 关闭WatchService
        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException e) {
                log.error("Failed to close WatchService", e);
            }
        }

        // 取消所有定时器
        cleanupDebounceTimers();

        watchKeys.clear();
        log.info("PluginDirWatcher stopped gracefully");
    }

    /**
     * 获取监控状态
     */
    public boolean isRunning() {
        return running.get();
    }

    /**
     * 获取监控的插件目录
     */
    public Path getPluginDirPath() {
        return pluginDirPath;
    }

    /**
     * 获取已跟踪的文件数量
     */
    public int getTrackedFilesCount() {
        return fileTimestamps.size();
    }

    /**
     * 获取正在监控的目录数量
     */
    public int getWatchedDirectoriesCount() {
        return watchKeys.size();
    }
}
