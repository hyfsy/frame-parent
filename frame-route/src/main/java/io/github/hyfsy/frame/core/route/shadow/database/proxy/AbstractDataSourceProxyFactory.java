
package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import javax.sql.DataSource;

import org.springframework.aop.framework.Advised;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;

import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfigs;

public abstract class AbstractDataSourceProxyFactory implements DataSourceProxyFactory, DisposableBean {

    @Autowired
    private ObjectProvider<ShadowDataSourceConfigs> dataSourceShadowConfigObjectProvider;

    private final AopDataSourceProxyFactory aopDataSourceProxyFactory = new AopDataSourceProxyFactory();

    @Override
    public DataSource create(DataSource dataSource) {
        if (dataSource instanceof Advised) {
            aopDataSourceProxyFactory.proxy(dataSource, this::createProxy);
            return dataSource;
        }
        return createProxy(dataSource);
    }

    protected ShadowDataSourceConfigs getDataSourceShadowConfig() {
        return dataSourceShadowConfigObjectProvider.getObject();
    }

    protected abstract DataSourceProxy createProxy(DataSource dataSource);

    @Override
    public void destroy() throws Exception {
        aopDataSourceProxyFactory.destroy();
    }
}
