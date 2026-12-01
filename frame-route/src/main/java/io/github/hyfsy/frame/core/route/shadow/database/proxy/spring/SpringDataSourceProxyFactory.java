
package io.github.hyfsy.frame.core.route.shadow.database.proxy.spring;

import java.util.Map;

import javax.sql.DataSource;

import io.github.hyfsy.frame.core.route.shadow.database.proxy.DataSourceProxyManager;

import io.github.hyfsy.frame.core.route.shadow.database.proxy.ReflectionDataSourceProxyFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.jdbc.datasource.lookup.DataSourceLookup;
import org.springframework.jdbc.datasource.lookup.DataSourceLookupFailureException;

public class SpringDataSourceProxyFactory extends ReflectionDataSourceProxyFactory {

    @Autowired
    private ObjectProvider<DataSourceProxyManager> dataSourceProxyManagerObjectProvider;

    @Override
    public boolean support(DataSource dataSource) {
        try {
            return dataSource.isWrapperFor(AbstractRoutingDataSource.class);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public DataSource create(DataSource dataSource) throws Exception {
        AbstractRoutingDataSource ds = dataSource.unwrap(AbstractRoutingDataSource.class);
        Object defaultTargetDataSource = get(ds, "defaultTargetDataSource");
        Map<Object, DataSource> resolvedDataSources = get(ds, "resolvedDataSources");
        if (resolvedDataSources == null) {
            Map<Object, Object> targetDataSources = get(ds, "targetDataSources");
            for (Map.Entry<Object, Object> entry : targetDataSources.entrySet()) {
                Object bean = entry.getValue();
                if (bean instanceof DataSource) {
                    entry.setValue(dataSourceProxyManagerObjectProvider.getObject().proxy((DataSource)bean));
                }
            }
            if (defaultTargetDataSource != null) {
                if (defaultTargetDataSource instanceof DataSource) {
                    set(ds, "defaultTargetDataSource",
                        dataSourceProxyManagerObjectProvider.getObject().proxy((DataSource)defaultTargetDataSource));
                }
            }
            DataSourceLookup dataSourceLookup = get(ds, "dataSourceLookup");
            ds.setDataSourceLookup(new DataSourceLookup() {
                @Override
                public DataSource getDataSource(String dataSourceName) throws DataSourceLookupFailureException {
                    return dataSourceProxyManagerObjectProvider.getObject()
                        .proxy(dataSourceLookup.getDataSource(dataSourceName));
                }
            });
        } else {
            for (Map.Entry<Object, DataSource> entry : resolvedDataSources.entrySet()) {
                DataSource bean = entry.getValue();
                entry.setValue(dataSourceProxyManagerObjectProvider.getObject().proxy(bean));
            }
            if (defaultTargetDataSource != null) {
                DataSource resolvedDefaultDataSource = get(ds, "resolvedDefaultDataSource");
                set(ds, "resolvedDefaultDataSource",
                    dataSourceProxyManagerObjectProvider.getObject().proxy(resolvedDefaultDataSource));
            }
        }
        return dataSource;
    }
}
