
package io.github.hyfsy.frame.core.route.shadow.database.proxy.shardingsphere;

import java.util.Map;

import javax.sql.DataSource;

import io.github.hyfsy.frame.core.route.shadow.database.proxy.DataSourceProxyManager;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.ReflectionDataSourceProxyFactory;
import org.apache.shardingsphere.driver.jdbc.core.datasource.ShardingSphereDataSource;
import org.apache.shardingsphere.infra.metadata.database.ShardingSphereDatabase;
import org.apache.shardingsphere.mode.manager.ContextManager;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

public class ShardingShpereDataSourceProxyFactory extends ReflectionDataSourceProxyFactory {

    @Autowired
    private ObjectProvider<DataSourceProxyManager> dataSourceProxyManagerObjectProvider;

    @Override
    public boolean support(DataSource dataSource) {
        try {
            return dataSource.isWrapperFor(ShardingSphereDataSource.class);
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public DataSource create(DataSource dataSource) throws Exception {
        ShardingSphereDataSource ds = dataSource.unwrap(ShardingSphereDataSource.class);
        ContextManager contextManager = get(ds, "contextManager");
        for (Map.Entry<String, ShardingSphereDatabase> entry : contextManager.getMetaDataContexts().getMetaData()
                .getDatabases().entrySet()) {
            String databaseName = entry.getKey();
            ShardingSphereDatabase database = entry.getValue();
            Map<String, DataSource> dataSources = database.getResource().getDataSources();
            for (Map.Entry<String, DataSource> dataSourceEntry : dataSources.entrySet()) {
                String key = dataSourceEntry.getKey();
                DataSource bean = dataSourceEntry.getValue();
                dataSourceEntry.setValue(dataSourceProxyManagerObjectProvider.getObject().proxy(bean));
            }
        }
        return dataSource;
    }
}
