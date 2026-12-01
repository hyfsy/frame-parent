package io.github.hyfsy.frame.plugin.demo.impl;

import io.github.hyfsy.frame.plugin.api.SqlPlugin;
import io.github.hyfsy.frame.plugin.api.impl.sql.FileSqlRunner;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * delete from t_test where c_id in (0, 1);
 */
public class TestSqlPluginImpl implements SqlPlugin {

    @Override
    public List<SqlRunner> sqlRunners() {
        return Arrays.asList(
                new TestSqlRunner(),
                new FileSqlRunner(getClass().getClassLoader().getResourceAsStream("demo-plugin-impl/sql/v001.sql"))
        );
    }

    public static class TestSqlRunner implements SqlRunner {

        @Override
        public List<String> sqlList(String dbType) {
            if ("mysql".equals(dbType)) {
                return Arrays.asList(
                        "insert into t_test (c_id) values (0);"
                );
            }
            else if ("oracle".equals(dbType)) {
                return Arrays.asList(
                        "insert into t_test (c_id) values (0);"
                );
            }
            return Arrays.asList(
                    "insert into t_test (c_id) values (0);"
            );
        }

        @Override
        public boolean executed(Connection connection, String dbType) throws SQLException {
            PreparedStatement preparedStatement = connection.prepareStatement("select c_id from t_test where c_id = 0;");
            ResultSet resultSet = preparedStatement.executeQuery();
            return resultSet.next();
        }
    }


    public static class TableChecker {
        public boolean tableExist(String tableName) {
            return false;
        }
        public boolean columnExist(String tableName, String columnName) {
            return false;
        }
        public boolean columnTypeMatch(String tableName, String columnName, String typeName) {
            return false;
        }

        /**
         * 0: exist
         * 1: not_exist
         * 2: exact
         * 3: contains
         * 4: regex
         */
        public boolean dataExistById(String tableName, String idColumnName, Number id) {
            return dataExist(tableName, idColumnName, idColumnName, id, null, 0);
        }
        public boolean dataExist(String tableName, String idColumnName, String valueColumnName, Number id, Object matchValue, int matchType) {
            return false;
        }

        public static enum Condition {
            EXACT,
            ;

            boolean match(Object value, Object matchValue) {
                return false;
            }
        }
    }
}
