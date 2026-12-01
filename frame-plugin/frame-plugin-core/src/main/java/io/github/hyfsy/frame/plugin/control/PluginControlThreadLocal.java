
package io.github.hyfsy.frame.plugin.control;

import io.github.hyfsy.frame.plugin.inner.InnerPlugin;
import io.github.hyfsy.frame.plugin.resource.PluginInstance;

import java.util.HashMap;
import java.util.Map;

/**
 * 内部使用
 * <p>
 * TODO 是否考虑放到方法参数上？
 */
public class PluginControlThreadLocal {

    private static final String PACKAGE_PATH_KEY = "PACKAGE_PATH";
    private static final String BEFORE_KEY = "BEFORE";

    private static final ThreadLocal<Map<String, Object>> threadLocal = ThreadLocal.withInitial(HashMap::new);

    public static void set(InnerPlugin innerPlugin) {
        Map<String, Object> map = threadLocal.get();

        if (!map.isEmpty()) {
            HashMap<String, Object> newMap = new HashMap<>();
            newMap.put(BEFORE_KEY, map);
            threadLocal.set(newMap);
            map = newMap;
        }

        PluginInstance currentPlugin = innerPlugin.getCurrentPlugin();
        map.put(PACKAGE_PATH_KEY, currentPlugin.getPluginPackage().getUrl().getPath());
    }

    public static String getPackagePath() {
        return (String)threadLocal.get().get(PACKAGE_PATH_KEY);
    }

    public static void remove() {
        Object oldMap = threadLocal.get().get(BEFORE_KEY);
        if (oldMap != null) {
            threadLocal.set((Map<String, Object>)oldMap);
        } else {
            threadLocal.remove();
        }
    }
}
