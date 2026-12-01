
package io.github.hyfsy.frame.core.route.shadow.database.proxy.hikari;

import io.github.hyfsy.frame.core.route.shadow.database.DataSourceMetadata;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceProxy;
import io.github.hyfsy.frame.core.route.shadow.database.sql.BizConnection;
import io.github.hyfsy.frame.core.route.shadow.database.sql.ShadowConnection;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

public class HikariShadowDataSourceProxy extends ShadowDataSourceProxy<HikariDataSource> {

    public HikariShadowDataSourceProxy(HikariDataSource dataSource, ShadowDataSourceConfigs shadowDataSourceConfigs) {
        super(dataSource, shadowDataSourceConfigs);
    }

    @Override
    protected String getType() {
        return "hikari";
    }

    @Override
    protected String getUrl(HikariDataSource datasource) {
        return datasource.getJdbcUrl();
    }

    @Override
    protected String getUserName(HikariDataSource datasource) {
        return datasource.getUsername();
    }

    @Override
    protected String getDriverClassName(HikariDataSource datasource) {
        return datasource.getDriverClassName();
    }

    @Override
    protected HikariDataSource createShadowDataSource(HikariDataSource dataSource, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {
        HikariDataSource hikariDataSource = new HikariDataSource();
        dataSource.copyStateTo(hikariDataSource);
        if (shadowDataSourceConfig.getShadowUrl() != null) {
            hikariDataSource.setJdbcUrl(shadowDataSourceConfig.getShadowUrl());
        }
        if (shadowDataSourceConfig.getShadowUsername() != null) {
            hikariDataSource.setUsername(shadowDataSourceConfig.getShadowUsername());
        }
        if (shadowDataSourceConfig.getShadowPassword() != null) {
            hikariDataSource.setPassword(shadowDataSourceConfig.getShadowPassword());
        }
        // if (shadowConfig.getShadowSchema() != null) {
        //     hikariDataSource.setSchema(shadowConfig.getShadowSchema());
        // }
        if (shadowDataSourceConfig.getShadowDriverClassName() != null) {
            hikariDataSource.setDriverClassName(shadowDataSourceConfig.getShadowDriverClassName());
        }
        // hikariDataSource.setDataSourceProperties(shadowConfig.getProperties());
        return hikariDataSource;
    }

    @Override
    protected Connection createBizConnection(HikariDataSource dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException {
        return new BizConnection(dataSource.getConnection(), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowTableConnection(HikariDataSource dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException {
        return new ShadowConnection(dataSource.getConnection(), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowDataSourceConnection(HikariDataSource dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException {
        return new ShadowConnection(dataSource.getConnection(), dataSourceMetadata);
    }

    @Override
    protected Connection createBizConnection(HikariDataSource dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException {
        return new BizConnection(dataSource.getConnection(username, password), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowTableConnection(HikariDataSource dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException {
        return new ShadowConnection(dataSource.getConnection(username, password), dataSourceMetadata);
    }

    @Override
    protected Connection createShadowDataSourceConnection(HikariDataSource dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException {
        return new ShadowConnection(dataSource.getConnection(username, password), dataSourceMetadata);
    }

}
