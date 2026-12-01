
package io.github.hyfsy.frame.core.route.shadow.database.proxy.mybatisplus;

import java.util.Map;

import javax.sql.DataSource;

import com.baomidou.dynamic.datasource.DynamicRoutingDataSource;
import com.baomidou.dynamic.datasource.ds.AbstractRoutingDataSource;
import com.baomidou.dynamic.datasource.ds.GroupDataSource;
import io.github.hyfsy.frame.core.route.Loggers;
import io.github.hyfsy.frame.core.route.shadow.database.proxy.DataSourceProxyManager;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import io.github.hyfsy.frame.core.route.shadow.database.proxy.ReflectionDataSourceProxyFactory;

/**
 * TODO 拿着数据源动态添加的情况，这种情况不考虑，且不支持
 */
public class MyBatisPlusDataSourceProxyFactory extends ReflectionDataSourceProxyFactory {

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
        AbstractRoutingDataSource abstractRoutingDataSource = dataSource.unwrap(AbstractRoutingDataSource.class);
        if (abstractRoutingDataSource instanceof DynamicRoutingDataSource) {
            DynamicRoutingDataSource ds = (DynamicRoutingDataSource)abstractRoutingDataSource;
            for (Map.Entry<String, DataSource> entry : ds.getDataSources().entrySet()) {
                DataSource bean = entry.getValue();
                entry.setValue(dataSourceProxyManagerObjectProvider.getObject().proxy(bean));
            }
            for (Map.Entry<String, GroupDataSource> entry : ds.getGroupDataSources().entrySet()) {
                GroupDataSource bean = entry.getValue();
                for (Map.Entry<String, DataSource> dataSourceEntry : bean.getDataSourceMap().entrySet()) {
                    dataSourceEntry
                        .setValue(dataSourceProxyManagerObjectProvider.getObject().proxy(dataSourceEntry.getValue()));
                }
            }
        } else {
            Loggers.ROUTE.warn("Not support to proxy MybatisPlus DataSource: {}", dataSource.getClass().getName());
        }

        return dataSource;
    }
}
