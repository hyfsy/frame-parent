
package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import io.github.hyfsy.frame.core.route.Loggers;
import org.springframework.beans.factory.annotation.Autowired;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;

public class DataSourceProxyManager {

    @Autowired(required = false)
    private List<DataSourceProxyFactory> factories = new ArrayList<>();

    public boolean isProxied(DataSource dataSource) {
        try {
            if (dataSource.isWrapperFor(DataSourceProxy.class)) {
                return true;
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    public DataSource proxy(DataSource dataSource) {
        Loggers.ROUTE.debug("Proxy dataSource instance before: {}", dataSource);
        DataSource proxied = dataSource;
        if (!isProxied(proxied)) {
            for (DataSourceProxyFactory factory : factories) {
                if (factory.support(proxied)) {
                    try {
                        proxied = factory.create(proxied);
                    } catch (Exception e) {
                        Loggers.ROUTE.warn("Failed to proxy dataSource: {}", dataSource.getClass().getName(), e);
                    }
                }
            }
        }
        Loggers.ROUTE.debug("Proxy dataSource instance after: {}", proxied);
        return proxied;
    }
}
