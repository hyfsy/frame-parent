
package io.github.hyfsy.frame.core.route.shadow.database;

import io.github.hyfsy.frame.core.route.shadow.database.proxy.DataSourceProxy;
import io.github.hyfsy.frame.core.route.shadow.database.util.DatabaseUtil;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.util.logging.Logger;

public abstract class ShadowDataSourceProxy<D extends DataSource> implements DataSourceProxy, AutoCloseable {

    private D dataSource;
    private DataSourceMetadata dataSourceMetadata;
    private ShadowDataSourceConfigs shadowDataSourceConfigs;
    private volatile D shadowDataSource;

    public ShadowDataSourceProxy(D dataSource, ShadowDataSourceConfigs shadowDataSourceConfigs) {
        this.dataSource = dataSource;
        this.shadowDataSourceConfigs = shadowDataSourceConfigs;
    }

    @Override
    public DataSource getTargetDataSource() {
        return dataSource;
    }

    public void setShadowDataSource(D shadowDataSource) {
        this.shadowDataSource = shadowDataSource;
    }

    @Override
    public Connection getConnection() throws SQLException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return createShadowTableConnection(dataSource, dataSourceMetadata);
                }
                else {
                    return createShadowDataSourceConnection(getShadowDataSource(shadowDataSourceConfig), dataSourceMetadata);
                }
            }
        }
        return createBizConnection(dataSource, dataSourceMetadata);
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return createShadowTableConnection(dataSource, dataSourceMetadata, username, password);
                }
                else {
                    return createShadowDataSourceConnection(getShadowDataSource(shadowDataSourceConfig), dataSourceMetadata, username, password);
                }
            }
        }
        return createBizConnection(dataSource, dataSourceMetadata, username, password);
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return (T)this;
        }

        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return dataSource.unwrap(iface);
                }
                else {
                    return getShadowDataSource(shadowDataSourceConfig).unwrap(iface);
                }
            }
        }
        return dataSource.unwrap(iface);
    }

    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        if (iface.isInstance(this)) {
            return true;
        }

        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return dataSource.isWrapperFor(iface);
                }
                else {
                    return getShadowDataSource(shadowDataSourceConfig).isWrapperFor(iface);
                }
            }
        }
        return dataSource.isWrapperFor(iface);
    }

    @Override
    public PrintWriter getLogWriter() throws SQLException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return dataSource.getLogWriter();
                }
                else {
                    return getShadowDataSource(shadowDataSourceConfig).getLogWriter();
                }
            }
        }
        return dataSource.getLogWriter();
    }

    @Override
    public void setLogWriter(PrintWriter out) throws SQLException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    dataSource.setLogWriter(out);
                }
                else {
                    getShadowDataSource(shadowDataSourceConfig).setLogWriter(out);
                }
            }
        }
        dataSource.setLogWriter(out);
    }

    @Override
    public void setLoginTimeout(int seconds) throws SQLException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    dataSource.setLoginTimeout(seconds);
                }
                else {
                    getShadowDataSource(shadowDataSourceConfig).setLoginTimeout(seconds);
                }
            }
        }
        dataSource.setLoginTimeout(seconds);
    }

    @Override
    public int getLoginTimeout() throws SQLException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return dataSource.getLoginTimeout();
                }
                else {
                    return getShadowDataSource(shadowDataSourceConfig).getLoginTimeout();
                }
            }
        }
        return dataSource.getLoginTimeout();
    }

    @Override
    public Logger getParentLogger() throws SQLFeatureNotSupportedException {
        if (shadowDataSourceConfigs.isEnabled()) {
            init();
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (shadowDataSourceConfig != null) {
                if (shadowDataSourceConfig.isShadowTable()) {
                    return dataSource.getParentLogger();
                }
                else {
                    try {
                        return getShadowDataSource(shadowDataSourceConfig).getParentLogger();
                    } catch (SQLException e) {
                        throw new SQLFeatureNotSupportedException(e);
                    }
                }
            }
        }
        return dataSource.getParentLogger();
    }

    @Override
    public void close() throws Exception {
        if (shadowDataSource != null && shadowDataSource instanceof AutoCloseable) {
            ((AutoCloseable)shadowDataSource).close();
            shadowDataSource = null;
            DatabaseUtil.clearCache();
        }
    }

    private volatile ShadowDataSourceConfig lastShadowDataSourceConfig;
    private void init() {
        if (shadowDataSourceConfigs.isEnabled()) {
            ShadowDataSourceConfig shadowDataSourceConfig = shadowDataSourceConfigs.getShadowConfig(getUrl(dataSource), getUserName(dataSource));
            if (lastShadowDataSourceConfig == null) {
                this.dataSourceMetadata = createDataSourceMetadata(dataSource, shadowDataSourceConfig);
                lastShadowDataSourceConfig = shadowDataSourceConfig;
            }
            else {
                if (!shadowDataSourceConfig.equals(lastShadowDataSourceConfig)) {
                    synchronized (this) {
                        if (!shadowDataSourceConfig.equals(lastShadowDataSourceConfig)) {
                            this.dataSourceMetadata = createDataSourceMetadata(dataSource, shadowDataSourceConfig);
                            try {
                                close();
                            } catch (Exception ignored) {
                            }
                            lastShadowDataSourceConfig = shadowDataSourceConfig;
                        }
                    }
                }
            }
        }
    }

    private D getShadowDataSource(ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {
        if (shadowDataSource == null) {
            synchronized (this) {
                if (shadowDataSource == null) {
                    shadowDataSource = createShadowDataSource(dataSource, shadowDataSourceConfig);
                }
            }
        }
        return shadowDataSource;
    }

    private DataSourceMetadata createDataSourceMetadata(D dataSource, ShadowDataSourceConfig shadowDataSourceConfig) {
        String type = getType();
        String url = getUrl(dataSource);
        String username = getUserName(dataSource);
        String driverClassName = getDriverClassName(dataSource);
        DataSourceMetadata dataSourceMetadata = new DataSourceMetadata();
        dataSourceMetadata.setKey(DatabaseUtil.getKey(url, username));
        dataSourceMetadata.setType(type);
        dataSourceMetadata.setUrl(url);
        dataSourceMetadata.setUserName(username);
        dataSourceMetadata.setDriverClassName(driverClassName);
        dataSourceMetadata.setDbType(DatabaseUtil.getDbType(url, driverClassName));
        dataSourceMetadata.setShadowConfig(shadowDataSourceConfig);
        return dataSourceMetadata;
    }

    protected abstract String getType();
    protected abstract String getUrl(D datasource);
    protected abstract String getUserName(D datasource);
    protected abstract String getDriverClassName(D datasource);
    protected abstract D createShadowDataSource(D dataSource, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException;
    protected abstract Connection createBizConnection(D dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException;
    protected abstract Connection createShadowTableConnection(D dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException;
    protected abstract Connection createShadowDataSourceConnection(D dataSource, DataSourceMetadata dataSourceMetadata) throws SQLException;
    protected abstract Connection createBizConnection(D dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException;
    protected abstract Connection createShadowTableConnection(D dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException;
    protected abstract Connection createShadowDataSourceConnection(D dataSource, DataSourceMetadata dataSourceMetadata, String username, String password) throws SQLException;
}
