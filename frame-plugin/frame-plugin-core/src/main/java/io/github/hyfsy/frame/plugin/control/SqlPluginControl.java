package io.github.hyfsy.frame.plugin.control;

import io.github.hyfsy.frame.plugin.Loggers;
import io.github.hyfsy.frame.plugin.PluginControl;
import io.github.hyfsy.frame.plugin.PluginException;
import io.github.hyfsy.frame.plugin.api.SqlPlugin;
import io.github.hyfsy.frame.plugin.config.PluginProperties;
import org.springframework.util.CollectionUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class SqlPluginControl implements PluginControl<SqlPlugin> {

    private final DataSource dataSource;
    private final PluginProperties pluginProperties;

    public SqlPluginControl(DataSource dataSource, PluginProperties pluginProperties) {
        this.dataSource = dataSource;
        this.pluginProperties = pluginProperties;
    }

    @Override
    public void enable(SqlPlugin plugin) {
        if (dataSource == null) {
            return;
        }
        List<SqlPlugin.SqlRunner> sqlRunners = plugin.sqlRunners();
        if (CollectionUtils.isEmpty(sqlRunners)) {
            return;
        }

        String dbType = JdbcUtils.getDbTypeByDataSource(dataSource).name();
        for (SqlPlugin.SqlRunner sqlRunner : sqlRunners) {
            try (Connection connection = dataSource.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    runSql(sqlRunner, dataSource, dbType, connection);
                    connection.commit();
                }
                catch (RunSqlPluginException e) {
                    throw e;
                }
                catch (Throwable t) {
                    connection.rollback();
                    throw new RunSqlPluginException("Failed to run sql in runner " + sqlRunner.getClass().getName(), t);
                }
            }
            catch (RunSqlPluginException e) {
                throw e;
            }
            catch (Throwable t) {
                throw new RunSqlPluginException("Failed to run sql in plugin " + plugin.getClass().getName(), t);
            }
        }

    }

    private void runSql(SqlPlugin.SqlRunner sqlRunner, DataSource dataSource, String dbType, Connection connection) throws SQLException {
        if (sqlRunner.executed(connection, dbType)) {
            return;
        }
        List<String> sqlList = sqlRunner.sqlList(dbType);
        for (String sql : sqlList) {
            // sql = translateIfNecessary(sql, dbType);
            Loggers.PLUGIN.info("Run plugin sql ==========> {}", sql);
            try (Statement statement = connection.createStatement()) {
                statement.execute(sql);
            }
            catch (SQLException e) {
                throw new RunSqlPluginException("Failed to run sql " + sql + " in runner " + sqlRunner.getClass().getName(), e);
            }
        }
    }

    // private String translateIfNecessary(String sql, String dbType) {
    //     if (!pluginProperties.getControl().getSql().isDialectTranslation()) {
    //         return sql;
    //     }
    //     try {
    //         if (Reflect.exist("org.apache.shardingsphere.sql.parser.api.SQLParserEngine")) {
    //             return SqlDialectTranslator.translate(sql, dbType);
    //         }
    //     } catch (Exception e) {
    //     }
    //     return sql;
    // }
    //
    // private static class SqlDialectTranslator {
    //     private static final String DEFAULT_FROM_DATABASE_TYPE = "MySQL";
    //     public static String translate(String sql, String dbType) {
    //         String fromDatabaseType = DEFAULT_FROM_DATABASE_TYPE;
    //         String toDatabaseType = mapDatabaseType(dbType);
    //         try {
    //             SQLParserEngine parserEngine = new SQLParserEngine(fromDatabaseType, new CacheOption(1, 1));
    //             ParseASTNode parseASTNode = parserEngine.parse(sql, false);
    //             // TODO 除mysql之外的format都不支持
    //             SQLVisitorEngine visitorEngine = new SQLVisitorEngine(toDatabaseType, "FORMAT", true, null);
    //             String translatedSql = visitorEngine.visit(parseASTNode);
    //             if (Loggers.PLUGIN.isDebugEnabled()) {
    //                 Loggers.PLUGIN.debug("SqlDialectTranslator origin sql: [{}], translated sql: [{}]", sql, translatedSql);
    //             }
    //             return translatedSql;
    //         } catch (Exception e) {
    //             Loggers.PLUGIN.warn("Failed to translate sql from {} to {}: {}", fromDatabaseType, toDatabaseType, sql, e);
    //             return sql;
    //         }
    //     }
    //
    //     private static String mapDatabaseType(String dbType) {
    //         switch (dbType) {
    //             case "mysql":
    //                 return "MySQL";
    //             case "oracle":
    //                 return "Oracle";
    //             case "kingbase":
    //                 return "PostgreSQL";
    //             case "gaussdb":
    //                 return "OpenGauss";
    //         }
    //         return dbType;
    //     }
    // }

    @Override
    public void disable(SqlPlugin plugin) {

    }

    private static class RunSqlPluginException extends PluginException {

        public RunSqlPluginException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    private static class JdbcUtils {

        public static DbType getDbTypeByDataSource(DataSource dataSource) {
            String url;
            try (Connection connection = dataSource.getConnection()) {
                url = connection.getMetaData().getURL();
            } catch (SQLException e) {
                return DbType.other;
            }
            DbType dbType = JdbcUtils.getDbTypeRaw(url);
            if (dbType == null) {
                throw new UnsupportedOperationException(
                        "Unknown database type url [" + url + "], please implement your own MessagePersistentService");
            }
            return dbType;
        }

        public static DbType getDbTypeRaw(String rawUrl) {
            if (rawUrl == null) {
                return null;
            }

            if (rawUrl.startsWith("jdbc:derby:") || rawUrl.startsWith("jdbc:log4jdbc:derby:")) {
                return DbType.derby;
            } else if (rawUrl.startsWith("jdbc:mysql:") || rawUrl.startsWith("jdbc:cobar:")
                    || rawUrl.startsWith("jdbc:log4jdbc:mysql:")) {
                return DbType.mysql;
            } else if (rawUrl.startsWith("jdbc:mariadb:")) {
                return DbType.mariadb;
            } else if (rawUrl.startsWith("jdbc:tidb:")) {
                return DbType.tidb;
            } else if (rawUrl.startsWith("jdbc:oracle:") || rawUrl.startsWith("jdbc:log4jdbc:oracle:")) {
                return DbType.oracle;
            } else if (rawUrl.startsWith("jdbc:alibaba:oracle:")) {
                return DbType.ali_oracle;
            } else if (rawUrl.startsWith("jdbc:oceanbase:oracle:")) {
                return DbType.oceanbase_oracle;
            } else if (rawUrl.startsWith("jdbc:oceanbase:")) {
                return DbType.oceanbase;
            } else if (rawUrl.startsWith("jdbc:microsoft:") || rawUrl.startsWith("jdbc:log4jdbc:microsoft:")) {
                return DbType.sqlserver;
            } else if (rawUrl.startsWith("jdbc:sqlserver:") || rawUrl.startsWith("jdbc:log4jdbc:sqlserver:")) {
                return DbType.sqlserver;
            } else if (rawUrl.startsWith("jdbc:sybase:Tds:") || rawUrl.startsWith("jdbc:log4jdbc:sybase:")) {
                return DbType.sybase;
            } else if (rawUrl.startsWith("jdbc:jtds:") || rawUrl.startsWith("jdbc:log4jdbc:jtds:")) {
                return DbType.jtds;
            } else if (rawUrl.startsWith("jdbc:fake:") || rawUrl.startsWith("jdbc:mock:")) {
                return DbType.mock;
            } else if (rawUrl.startsWith("jdbc:postgresql:") || rawUrl.startsWith("jdbc:log4jdbc:postgresql:")) {
                return DbType.postgresql;
            } else if (rawUrl.startsWith("jdbc:edb:")) {
                return DbType.edb;
            } else if (rawUrl.startsWith("jdbc:hsqldb:") || rawUrl.startsWith("jdbc:log4jdbc:hsqldb:")) {
                return DbType.hsql;
            } else if (rawUrl.startsWith("jdbc:odps:")) {
                return DbType.odps;
            } else if (rawUrl.startsWith("jdbc:db2:")) {
                return DbType.db2;
            } else if (rawUrl.startsWith("jdbc:sqlite:")) {
                return DbType.sqlite;
            } else if (rawUrl.startsWith("jdbc:ingres:")) {
                return DbType.ingres;
            } else if (rawUrl.startsWith("jdbc:h2:") || rawUrl.startsWith("jdbc:log4jdbc:h2:")) {
                return DbType.h2;
            } else if (rawUrl.startsWith("jdbc:mckoi:")) {
                return DbType.mock;
            } else if (rawUrl.startsWith("jdbc:cloudscape:")) {
                return DbType.cloudscape;
            } else if (rawUrl.startsWith("jdbc:informix-sqli:") || rawUrl.startsWith("jdbc:log4jdbc:informix-sqli:")) {
                return DbType.informix;
            } else if (rawUrl.startsWith("jdbc:timesten:")) {
                return DbType.timesten;
            } else if (rawUrl.startsWith("jdbc:as400:")) {
                return DbType.as400;
            } else if (rawUrl.startsWith("jdbc:sapdb:")) {
                return DbType.sapdb;
            } else if (rawUrl.startsWith("jdbc:JSQLConnect:")) {
                return DbType.JSQLConnect;
            } else if (rawUrl.startsWith("jdbc:JTurbo:")) {
                return DbType.JTurbo;
            } else if (rawUrl.startsWith("jdbc:firebirdsql:")) {
                return DbType.firebirdsql;
            } else if (rawUrl.startsWith("jdbc:interbase:")) {
                return DbType.interbase;
            } else if (rawUrl.startsWith("jdbc:pointbase:")) {
                return DbType.pointbase;
            } else if (rawUrl.startsWith("jdbc:edbc:")) {
                return DbType.edbc;
            } else if (rawUrl.startsWith("jdbc:mimer:multi1:")) {
                return DbType.mimer;
            } else if (rawUrl.startsWith("jdbc:dm:")) {
                return DbType.dm;
            } else if (rawUrl.startsWith("jdbc:kingbase:") || rawUrl.startsWith("jdbc:kingbase8:")) {
                return DbType.kingbase;
            } else if (rawUrl.startsWith("jdbc:gbase:")) {
                return DbType.gbase;
            } else if (rawUrl.startsWith("jdbc:xugu:")) {
                return DbType.xugu;
            } else if (rawUrl.startsWith("jdbc:log4jdbc:")) {
                return DbType.log4jdbc;
            } else if (rawUrl.startsWith("jdbc:hive:")) {
                return DbType.hive;
            } else if (rawUrl.startsWith("jdbc:hive2:")) {
                return DbType.hive;
            } else if (rawUrl.startsWith("jdbc:phoenix:")) {
                return DbType.phoenix;
            } else if (rawUrl.startsWith("jdbc:kylin:")) {
                return DbType.kylin;
            } else if (rawUrl.startsWith("jdbc:elastic:")) {
                return DbType.elastic_search;
            } else if (rawUrl.startsWith("jdbc:clickhouse:")) {
                return DbType.clickhouse;
            } else if (rawUrl.startsWith("jdbc:presto:")) {
                return DbType.presto;
            } else if (rawUrl.startsWith("jdbc:trino:")) {
                return DbType.trino;
            } else if (rawUrl.startsWith("jdbc:inspur:")) {
                return DbType.kdb;
            } else if (rawUrl.startsWith("jdbc:polardb")) {
                return DbType.polardb;
            } else if (rawUrl.startsWith("jdbc:highgo:")) {
                return DbType.highgo;
            } else if (rawUrl.startsWith("jdbc:pivotal:greenplum:") || rawUrl.startsWith("jdbc:datadirect:greenplum:")) {
                return DbType.greenplum;
            } else if (rawUrl.startsWith("jdbc:opengauss:") || rawUrl.startsWith("jdbc:gaussdb:")
                    || rawUrl.startsWith("jdbc:dws:iam:")) {
                return DbType.gaussdb;
            } else {
                return null;
            }
        }
    }

    private static enum DbType {
        other(1 << 0), //
        jtds(1 << 1), //
        hsql(1 << 2), //
        db2(1 << 3), //
        postgresql(1 << 4), //
        sqlserver(1 << 5), //
        oracle(1 << 6), //
        mysql(1 << 7), //
        mariadb(1 << 8), //
        derby(1 << 9), //
        hive(1 << 10), //
        h2(1 << 11), //
        dm(1 << 12), //
        kingbase(1 << 13), //
        gbase(1 << 14), //
        oceanbase(1 << 15), //
        informix(1 << 16), //
        odps(1 << 17), //
        teradata(1 << 18), //
        phoenix(1 << 19), //
        edb(1 << 20), //
        kylin(1 << 21), //
        sqlite(1 << 22), //
        ads(1 << 23), //
        presto(1 << 24), //
        elastic_search(1 << 25), //
        hbase(1 << 26), //
        drds(1 << 27), //
        clickhouse(1 << 28), //
        blink(1 << 29), //
        antspark(1 << 30), //
        oceanbase_oracle(1 << 31), //
        polardb(1 << 32), //
        ali_oracle(1 << 33), //
        mock(1 << 34), //
        sybase(1 << 35), //
        highgo(1 << 36), //
        ingres(0), //
        cloudscape(0), //
        timesten(0), //
        as400(0), //
        sapdb(0), //
        kdb(0), //
        log4jdbc(0), //
        xugu(0), //
        firebirdsql(0), //
        JSQLConnect(0), //
        JTurbo(0), //
        interbase(0), //
        pointbase(0), //
        edbc(0), //
        mimer(0), //
        tidb(0), //
        trino(0), //
        greenplum(0), //
        gaussdb(0), //
        ;

        public final long mask;

        DbType(long mask) {
            this.mask = mask;
        }

    }
}
