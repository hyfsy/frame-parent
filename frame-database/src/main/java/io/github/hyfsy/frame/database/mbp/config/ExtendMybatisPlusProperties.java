
package io.github.hyfsy.frame.database.mbp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("mybatis-plus")
public class ExtendMybatisPlusProperties {

    private final Plugins plugins = new Plugins();

    public Plugins getPlugins() {
        return plugins;
    }

    /**
     * 扩展插件配置
     */
    public static final class Plugins {

        private final Tenant tenant = new Tenant();
        private final DataPermission dataPermission = new DataPermission();

        public Tenant getTenant() {
            return tenant;
        }

        public DataPermission getDataPermission() {
            return dataPermission;
        }

        /**
         * 多租户插件
         */
        public static final class Tenant {

            /**
             * 是否启用多租户插件
             */
            private boolean enabled = true;

            /**
             * 多租户校验忽略的表
             */
            private List<String> ignoreTables;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public List<String> getIgnoreTables() {
                return ignoreTables;
            }

            public void setIgnoreTables(List<String> ignoreTables) {
                this.ignoreTables = ignoreTables;
            }
        }

        /**
         * 数据权限插件
         */
        public static final class DataPermission {

            /**
             * 是否启用数据权限插件
             */
            private boolean enabled = true;

            /**
             * 数据权限校验支持的表
             */
            private List<String> supportTables;

            public boolean isEnabled() {
                return enabled;
            }

            public void setEnabled(boolean enabled) {
                this.enabled = enabled;
            }

            public List<String> getSupportTables() {
                return supportTables;
            }

            public void setSupportTables(List<String> supportTables) {
                this.supportTables = supportTables;
            }
        }
    }
}
