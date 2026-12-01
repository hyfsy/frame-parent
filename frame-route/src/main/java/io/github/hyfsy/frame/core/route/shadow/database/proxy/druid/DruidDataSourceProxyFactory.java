
package io.github.hyfsy.frame.core.route.shadow.database.proxy.druid;

import javax.sql.DataSource;

import com.alibaba.druid.pool.DruidDataSource;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceProxy;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.AbstractDataSourceProxyFactory;

public class DruidDataSourceProxyFactory extends AbstractDataSourceProxyFactory {

    @Override
    public boolean support(DataSource dataSource) {
        return dataSource instanceof DruidDataSource;
    }

    protected ShadowDataSourceProxy<DruidDataSource> createProxy(DataSource dataSource) {
        return new DruidShadowDataSourceProxy((DruidDataSource)dataSource, getDataSourceShadowConfig());
    }

}
