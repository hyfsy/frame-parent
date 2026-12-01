package io.github.hyfsy.frame.plugin.demo.impl;

import io.github.hyfsy.frame.plugin.api.impl.sql.FileSqlPlugin;

/**
 * delete from t_test where c_id in (0, 1);
 */
public class TestSqlPluginImpl2 extends FileSqlPlugin {

    public TestSqlPluginImpl2() {
        super("demo-plugin-impl/sql", "v001.sql");
    }
}
