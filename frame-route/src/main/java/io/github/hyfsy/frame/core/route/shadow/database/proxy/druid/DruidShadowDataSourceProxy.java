
package io.github.hyfsy.frame.core.route.shadow.database.proxy.druid;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.pool.DruidPooledConnection;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.druid.sql.DruidBizConnection;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.druid.sql.DruidShadowConnection;
import io.github.hyfsy.frame.core.route.shadow.database.DataSourceMetadata;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceProxy;

public class DruidShadowDataSourceProxy extends ShadowDataSourceProxy<DruidDataSource> {

    public DruidShadowDataSourceProxy(DruidDataSource dataSource, ShadowDataSourceConfigs shadowDataSourceConfigs) {
        super(dataSource, shadowDataSourceConfigs);
    }

    @Override
    protected String getType() {
        return "druid";
    }

    @Override
    protected String getUrl(DruidDataSource datasource) {
        return datasource.getUrl();
    }

    @Override
    protected String getUserName(DruidDataSource datasource) {
        return datasource.getUsername();
    }

    @Override
    protected String getDriverClassName(DruidDataSource datasource) {
        return datasource.getDriverClassName();
    }

    @Override
    protected DruidDataSource createShadowDataSource(DruidDataSource dataSource, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {
        DruidDataSource druidDataSource = dataSource.cloneDruidDataSource();
        if (shadowDataSourceConfig.getShadowUrl() != null) {
            druidDataSource.setUrl(shadowDataSourceConfig.getShadowUrl());
        }
        if (shadowDataSourceConfig.getShadowUsername() != null) {
            druidDataSource.setUsername(shadowDataSourceConfig.getShadowUsername());
        }
        if (shadowDataSourceConfig.getShadowPassword() != null) {
            druidDataSource.setPassword(shadowDataSourceConfig.getShadowPassword());
        }
        if (shadowDataSourceConfig.getShadowSchema() != null) {
            // DruidDataSource.setSchema(shadowConfig.getShadowSchema());
        }
        if (shadowDataSourceConfig.getShadowDriverClassName() != null) {
            druidDataSource.setDriverClassName(shadowDataSourceConfig.getShadowDriverClassName());
        }
        Properties properties = new Properties();
        for (Map.Entry<String, String> entry : shadowDataSourceConfig.getProperties().entrySet()) {
            properties.setProperty(entry.getKey(), entry.getValue());
        }
        druidDataSource.configFromPropety(properties);
        return druidDataSource;
    }

    @Override
    protected Connection createBizConnection(DruidDataSource dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException {
        return new DruidBizConnection(dataSource.getConnection(), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowTableConnection(DruidDataSource dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException {
        return new DruidShadowConnection(dataSource.getConnection(), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowDataSourceConnection(DruidDataSource dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException {
        return new DruidShadowConnection(dataSource.getConnection(), dataSourceMetadata);
    }

    @Override
    protected Connection createBizConnection(DruidDataSource dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException {
        return new DruidBizConnection((DruidPooledConnection) dataSource.getConnection(username, password), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowTableConnection(DruidDataSource dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException {
        return new DruidShadowConnection((DruidPooledConnection) dataSource.getConnection(username, password), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowDataSourceConnection(DruidDataSource dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException {
        return new DruidShadowConnection((DruidPooledConnection) dataSource.getConnection(username, password), dataSourceMetadata);
    }

}
