package io.github.hyfsy.frame.plugin.api;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface SqlPlugin extends Plugin {

    List<SqlRunner> sqlRunners();

    // default boolean continueOnError() {
    //     return false;
    // }

    public interface SqlRunner {
        List<String> sqlList(String dbType);
        boolean executed(Connection connection, String dbType) throws SQLException;
    }
}
