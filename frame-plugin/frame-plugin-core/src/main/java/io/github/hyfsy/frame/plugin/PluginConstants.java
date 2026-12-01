
package io.github.hyfsy.frame.plugin;

import io.github.hyfsy.frame.plugin.client.v4.PluginApiConstants;

import java.io.File;

public class PluginConstants {

    public static final String DEFAULT_API_PATH = PluginApiConstants.DEFAULT_API_PATH;

    public static final String API_PLUGIN_URL = PluginApiConstants.API_PLUGIN_URL;

    public static final String DEFAULT_PLUGIN_DIR = System.getProperty("user.home") + File.separator + ".plugins";

    public static final int DEFAULT_MAX_HISTORY_SIZE = 20;

}
