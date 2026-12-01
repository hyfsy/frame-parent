package io.github.hyfsy.frame.core.route.shadow.database.proxy;

import javax.sql.DataSource;

public interface DataSourceProxy extends DataSource {
    DataSource getTargetDataSource();
}
