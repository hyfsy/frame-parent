
package io.github.hyfsy.frame.plugin;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PluginUtil {

    public static void checkException(PluginInstanceResult result) throws PluginException {
        checkException(Collections.singletonList(result));
    }

    public static void checkException(List<PluginInstanceResult> results) throws PluginException {
        PluginException exception = null;
        for (PluginInstanceResult result : results) {
            Throwable ex = result.getException();
            if (ex != null) {
                if (exception == null) {
                    exception = new PluginException("Check plugin exception", ex);
                } else {
                    exception.addSuppressed(ex);
                }
            }
        }

        if (exception != null) {
            throw exception;
        }
    }

    public static File createTempFile(File file) {
        File tempFile = PluginUtil.createTempFile();
        try {
            Files.copy(file.toPath(), tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return tempFile;
        } catch (IOException e) {
            throw new PluginException("Create temp file failed", e);
        }
    }

    public static File createTempFile() {
        try {
            File tempFile = File.createTempFile("plugin-", "-tmp.jar");
            tempFile.deleteOnExit();
            return tempFile;
        } catch (IOException e) {
            throw new PluginException("Create temp file failed", e);
        }
    }

    public static List<File> getPluginFiles(File dir) {
        List<File> files = new ArrayList<>();
        collectPluginFiles(files, dir);
        return files;
    }

    private static void collectPluginFiles(List<File> files, File file) {
        if (!file.exists()) {
            return;
        }
        if (file.isFile()) {
            if (isPluginFile(file)) {
                files.add(file);
            }
        } else {
            if (!supportPluginDirectory(file)) {
                return;
            }
            File[] fs = file.listFiles();
            if (fs != null) {
                for (File f : fs) {
                    collectPluginFiles(files, f);
                }
            }
        }
    }

    private static boolean isPluginFile(File file) {
        return file.getName().endsWith(".jar");
    }

    private static boolean supportPluginDirectory(File dir) {
        if (dir.getName().equals("disabled")) {
            return false;
        }
        return true;
    }

}
