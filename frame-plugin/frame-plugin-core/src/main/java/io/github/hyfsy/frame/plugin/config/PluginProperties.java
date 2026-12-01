
package io.github.hyfsy.frame.plugin.config;

import io.github.hyfsy.frame.common.constant.FrameConstants;
import io.github.hyfsy.frame.plugin.PluginConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(FrameConstants.PROPERTY_PREFIX + ".plugin")
public class PluginProperties {

    /**
     * 是否启用插件功能
     */
    private boolean enabled = true;

    /**
     * 内置插件控制器
     */
    private final Control control = new Control();

    /**
     * 插件控制面API前缀
     */
    private String apiPath = PluginConstants.DEFAULT_API_PATH;

    /**
     * 默认插件加载目录
     */
    private String loadDir = PluginConstants.DEFAULT_PLUGIN_DIR;

    /**
     * 插件版本最大历史
     */
    private int maxHistory = PluginConstants.DEFAULT_MAX_HISTORY_SIZE;

    /**
     * 插件类注册到应用类加载器内
     */
    private boolean appendToAppClassLoaderSearch = true;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Control getControl() {
        return control;
    }

    public String getApiPath() {
        return apiPath;
    }

    public void setApiPath(String apiPath) {
        this.apiPath = apiPath;
    }

    public String getLoadDir() {
        return loadDir;
    }

    public void setLoadDir(String loadDir) {
        this.loadDir = loadDir;
    }

    public int getMaxHistory() {
        return maxHistory;
    }

    public void setMaxHistory(int maxHistory) {
        this.maxHistory = maxHistory;
    }

    public boolean isAppendToAppClassLoaderSearch() {
        return appendToAppClassLoaderSearch;
    }

    public void setAppendToAppClassLoaderSearch(boolean appendToAppClassLoaderSearch) {
        this.appendToAppClassLoaderSearch = appendToAppClassLoaderSearch;
    }

    /**
     * 内置控制器
     */
    public static class Control {
        /**
         * 自控插件控制器
         */
        private final Bootable bootable = new Bootable();
        /**
         * AOP插件控制器
         */
        private final SimpleAop simpleAop = new SimpleAop();

        /**
         * SQL插件控制器
         */
        private final Sql sql = new Sql();

        public Bootable getBootable() {
            return bootable;
        }

        public SimpleAop getSimpleAop() {
            return simpleAop;
        }

        public Sql getSql() {
            return sql;
        }

        public static class Bootable {

            /**
             * 是否启用插件功能
             */
            private boolean enabled = true;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

        }

        public static class SimpleAop {

            /**
             * 是否启用插件功能
             */
            private boolean enabled = true;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

        }

        public static class Sql {

            /**
             * 是否启用插件功能
             */
            private boolean enabled = true;

            // /**
            //  * 是否默认sql为mysql方言并支持根据数据库进行方言自动转换（需存在ShardingSphere依赖）
            //  */
            // private boolean dialectTranslation = false;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            // public boolean isDialectTranslation() {
            //     return dialectTranslation;
            // }
            //
            // public void setDialectTranslation(boolean dialectTranslation) {
            //     this.dialectTranslation = dialectTranslation;
            // }
        }
    }
}
