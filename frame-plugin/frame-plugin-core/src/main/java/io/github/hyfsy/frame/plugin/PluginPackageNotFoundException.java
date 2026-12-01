
package io.github.hyfsy.frame.plugin;

import java.io.File;

public class PluginPackageNotFoundException extends PluginException {
    
    private final File file;

    public PluginPackageNotFoundException(File file) {
        super("No plugin package found in " + file.getAbsolutePath());
        this.file = file;
    }

    public File getFile() {
        return file;
    }
}
