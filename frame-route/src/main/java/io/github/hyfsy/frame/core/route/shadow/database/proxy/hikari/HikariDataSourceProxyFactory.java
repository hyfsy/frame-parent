
package io.github.hyfsy.frame.core.route.shadow.database.proxy.hikari;

import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceProxy;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.AbstractDataSourceProxyFactory;
import com.zaxxer.hikari.HikariDataSource;

import javax.sql.DataSource;

public class HikariDataSourceProxyFactory extends AbstractDataSourceProxyFactory {

    @Override
    public boolean support(DataSource dataSource) {
        return dataSource instanceof HikariDataSource;
    }

    protected ShadowDataSourceProxy<HikariDataSource> createProxy(DataSource dataSource) {
        return new HikariShadowDataSourceProxy((HikariDataSource)dataSource, getDataSourceShadowConfig());
    }

}
