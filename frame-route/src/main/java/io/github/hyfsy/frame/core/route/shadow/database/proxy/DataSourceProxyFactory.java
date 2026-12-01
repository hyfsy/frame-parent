package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import javax.sql.DataSource;

public interface DataSourceProxyFactory {

    boolean support(DataSource dataSource);

    DataSource create(DataSource dataSource) throws Exception;

}
