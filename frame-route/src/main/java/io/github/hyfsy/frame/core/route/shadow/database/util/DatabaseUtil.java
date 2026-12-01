package io.github.hyfsy.frame.core.route.shadow.database.util;

import com.alibaba.druid.util.JdbcUtils;
import io.github.hyfsy.frame.core.route.shadow.database.DataSourceMetadata;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;

public class DatabaseUtil {

    public static String getKey(String url, String username) {
        int i = url.indexOf("?");
        String key = url;
        if (i > 0) {
            key = url.substring(0, i);
        }
        if (username != null) {
            key += "|" + username;
        }
        return key;
    }

    public static String getDbType(String url, String driverClassName) {
        // TODO druid dependencies not found
        return JdbcUtils.getDbType(url, driverClassName);
    }

    public static String replaceSQL(String sql, DataSourceMetadata dataSourceMetadata) {
        ShadowDataSourceConfig shadowDataSourceConfig = dataSourceMetadata.getShadowConfig();
        if (shadowDataSourceConfig != null) {
            if (shadowDataSourceConfig.isShadowTable()) {
                sql = DatabaseUtil.replaceTable(sql, dataSourceMetadata);
            }
            else {
                sql = DatabaseUtil.replaceSchema(sql, dataSourceMetadata);
            }
        }
        return sql;
    }

    public static String replaceTable(String sql, DataSourceMetadata dataSourceMetadata) {
        try {
            return SqlParser.replaceTable(sql, dataSourceMetadata.getKey(), dataSourceMetadata.getDbType(), dataSourceMetadata.getType(), dataSourceMetadata.getShadowConfig());
        } catch (Exception e) {
            return sql;
        }
    }

    public static String replaceSchema(String sql, DataSourceMetadata dataSourceMetadata) {
        try {
            return SqlParser.replaceSchema(sql, dataSourceMetadata.getKey(), dataSourceMetadata.getDbType(), dataSourceMetadata.getShadowConfig());
        } catch (Exception e) {
            return sql;
        }
    }

    public static void clearCache() {
        SqlParser.clear();
    }
}
