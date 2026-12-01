/**
 * Copyright 2021 Shulie Technology, Co.Ltd
 * Email: shulie@shulie.io
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.apache.org/licenses/LICENSE-2.0
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.github.hyfsy.frame.core.route.shadow.database.util;

import java.io.StringWriter;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlRenameTableStatement;
import com.alibaba.druid.sql.parser.SQLParserUtils;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import com.alibaba.druid.util.JdbcUtils;
import io.github.hyfsy.frame.core.route.shadow.ShadowConstants;
import io.github.hyfsy.frame.core.route.shadow.database.ShadowDataSourceConfig;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

/**
 * <p>{@code } instances should NOT be constructed in
 * standard programming. </p>
 * <p>This constructor is public to permit tools that require a JavaBean
 * instance to operate.</p>
 */
public class SqlParser {
    private final static Logger LOGGER = LoggerFactory.getLogger(SqlParser.class);
    public static String lowerCase;
    private static LoadingCache<String, TableParserResult> cacheSqlTablesBuilder = CacheBuilder.newBuilder()
            .maximumSize(300).expireAfterAccess(5 * 60, TimeUnit.SECONDS).build(

                    new CacheLoader<String, TableParserResult>() {
                        @Override
                        public TableParserResult load(String name) throws Exception {
                            try {
                                String[] args = StringUtils.splitByWholeSeparator(name, "$$$$");
                                String sql = args[0];
                                String dbType = args[1];
                                if ("null".equals(dbType)) {
                                    dbType = null;
                                }
                                return parseTables(sql, dbType);
                            } catch (SQLException e) {
                                return TableParserResult.EMPTY;
                            }
                        }
                    }

            );
    private static LoadingCache<Key, String> cacheTableModeBuilder = CacheBuilder.newBuilder()
            .maximumSize(300).expireAfterAccess(5 * 60, TimeUnit.SECONDS).build(

                    new CacheLoader<Key, String>() {
                        @Override
                        public String load(Key k) throws Exception {
                            String name = k.key;
                            ShadowDataSourceConfig shadowDataSourceConfig = k.shadowDataSourceConfig;
                            String[] args = StringUtils.splitByWholeSeparator(name, "$$$$");
                            String sql = args[0];
                            String key = args[1];
                            String dbType = args[2];
                            if ("null".equals(dbType)) {
                                dbType = null;
                            }
                            String midType = args[3];
                            return parseAndReplaceTableNames(sql, key, dbType, midType, shadowDataSourceConfig);
                        }
                    }

            );
    private static LoadingCache<Key, String> cacheSchemaModeBuilder = CacheBuilder.newBuilder()
            .maximumSize(300).expireAfterAccess(5 * 60, TimeUnit.SECONDS).build(

                    new CacheLoader<Key, String>() {
                        @Override
                        public String load(Key k) throws Exception {
                            String name = k.key;
                            ShadowDataSourceConfig shadowDataSourceConfig = k.shadowDataSourceConfig;
                            String[] args = StringUtils.splitByWholeSeparator(name, "$$$$");
                            String sql = args[0];
                            String key = args[1];
                            String dbType = args[2];
                            if ("null".equals(dbType)) {
                                dbType = null;
                            }
                            return parseAndReplaceSchema(sql, key, dbType, shadowDataSourceConfig);
                        }
                    }

            );

    public static void clear() {
        cacheSchemaModeBuilder.invalidateAll();
        cacheTableModeBuilder.invalidateAll();
    }

    public static void release() {
        cacheSchemaModeBuilder.invalidateAll();
        cacheTableModeBuilder.invalidateAll();
        cacheSqlTablesBuilder.invalidateAll();
    }

    public static TableParserResult getTables(String sql, String dbType) {
        String innerDbtype = dbType;
        //影子表压测
        try {
            return cacheSqlTablesBuilder.get(sql + "$$$$" + innerDbtype);
        } catch (Throwable e) {
            LOGGER.error("parse sql tables error. sql={}, dbType={} ", sql, dbType, e);
            return TableParserResult.EMPTY;
        }
    }

    private static class Key {
        public String key;
        public ShadowDataSourceConfig shadowDataSourceConfig;

        public Key(String key, ShadowDataSourceConfig shadowDataSourceConfig) {
            this.key = key;
            this.shadowDataSourceConfig = shadowDataSourceConfig;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Key key1 = (Key) o;
            return Objects.equals(key, key1.key);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key);
        }
    }

    private static TableParserResult parseTables(String sql, String dbTypeName) throws SQLException {
        DbType dbType = DbType.of(dbTypeName);
        boolean isSelect = true;
        List<String> tables = new ArrayList<String>();
        SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, dbTypeName);
        if (parser == null) {
            throw new SQLException("dbType not support dbType" + dbTypeName + " sql" + sql);
        }
        // 使用Parser解析生成AST，这里SQLStatement就是AST
        final StringWriter val = new StringWriter();
        try {
            final List<SQLStatement> sqlStatements = parser.parseStatementList();

            for (final SQLStatement sqlStatement : sqlStatements) {
                if (!(sqlStatement instanceof SQLSelectStatement)) {
                    isSelect = false;
                }
                SQLASTOutputVisitor visitor = SQLUtils.createOutputVisitor(val, dbType);
                SchemaStatVisitor visitor2 = SQLUtils.createSchemaStatVisitor(dbType);
                sqlStatement.accept(visitor2);
                final Map<TableStat.Name, TableStat> map2 = visitor2.getTables();
                for (final TableStat.Name name : map2.keySet()) {
                    /**
                     * 过滤掉函数
                     */
                    String tableName = name.getName();
                    if (StringUtils.indexOf(tableName, '(') != -1 && StringUtils.indexOf(tableName, ')') != -1) {
                        continue;
                    }
                    if ("DUAL".equalsIgnoreCase(tableName)) {
                        continue;
                    }
                    //这里的表名可能会带 schema，如 test.user
                    tableName = StringUtils.replace(tableName, "\"", "");
                    if (!tables.contains(tableName)) {
                        tables.add(tableName);
                    }
                }
                sqlStatement.accept(visitor);
            }
        } catch (Throwable e) {
            throw new SQLException("Wrong sql:" + sql, e);
        }
        return new TableParserResult(tables, isSelect);
    }

    public static String replaceTable(String sql, String dbConnectionKey, String dbType, String midType, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {
        String key = dbConnectionKey;
        String innerDbtype = dbType;
        //影子表压测
        try {
            Key k = new Key(sql + "$$$$" + key + "$$$$" + innerDbtype + "$$$$" + midType, shadowDataSourceConfig);
            return cacheTableModeBuilder.get(k);
        } catch (Throwable e) {
            LOGGER.error("replace table to shadow table error. sql={}, key={}, dbType={}", sql, dbConnectionKey, dbType,
                    e);
            SQLException exception = null;
            if (e instanceof SQLException) {
                exception = (SQLException) e;
            } else if (e.getCause() != null && e.getCause() instanceof SQLException) {
                exception = (SQLException) e.getCause();
            } else {
                exception = new SQLException(e);
            }
            recordDebugFlow(sql, e, "replaceTable");
            throw exception;
        }
    }

    public static String replaceSchema(String sql, String dbConnectionKey, String dbType, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {
        String key = dbConnectionKey;
        String innerDbtype = dbType;
        //影子表压测
        try {
            Key k = new Key(sql + "$$$$" + key + "$$$$" + innerDbtype, shadowDataSourceConfig);
            return cacheSchemaModeBuilder.get(k);
        } catch (Throwable e) {
            LOGGER.error("replace schema to shadow schema error. sql={}, key={}, dbType={}", sql, dbConnectionKey,
                    dbType, e);
            SQLException exception = new SQLException(e);
            recordDebugFlow(sql, exception, "replaceSchema");
            throw exception;
        }
    }

    private static void recordDebugFlow(final Object params, final Object returnObj, final String method) {
    }

    private static String toShadowTable(String table, ShadowDataSourceConfig config) {
        if (!config.isShadowDatabaseWithTable()) {
            return table;
        }
        if (!config.isShadowDatabaseWithShadowTable()) {
            return table;
        }
        if (isShadowPrefix(table, config.getShadowPrefix())) {
            return table;
        }
        return addShadowPrefix(table, config.getShadowPrefix());
    }

    private static String toShadowSchema(String schema, ShadowDataSourceConfig config) {
        if (StringUtils.isBlank(schema)) {
            return null;
        }

        if (!config.isShadowDatabaseWithShadowSchema()) {
            return schema;
        }

        if (StringUtils.equals(schema, config.getSchema())) {
            return config.getShadowSchema();
        } else {
            //兼容 ORACLE
            if (StringUtils.startsWith(schema, "C##")) {
                final String oldSchema = StringUtils.substring(schema, StringUtils.indexOf(schema, "C##") + 3);
                if (!isShadowPrefix(oldSchema, config.getShadowPrefix())) {
                    return "C##" + addShadowPrefix(oldSchema, config.getShadowPrefix());
                }
            } else {
                if (!isShadowPrefix(schema, config.getShadowPrefix())) {
                    return addShadowPrefix(schema, config.getShadowPrefix());
                }
            }
        }
        return schema;
    }

    private static boolean isShadowPrefix(String value, String prefix) {
        if (StringUtils.isBlank(value)) {
            return false;
        }
        if (prefix == null) {
            prefix = ShadowConstants.PREFIX; // DEFAULT
        }
        if (prefix.length() > value.length()) {
            return false;
        }
        for (int i = 0, len = prefix.length(); i < len; i++) {
            char p = prefix.charAt(i);
            char c = value.charAt(i);
            if (Character.toLowerCase(c) != Character.toLowerCase(p)) {
                return false;
            }
        }
        return true;
    }

    private static String addShadowPrefix(String value, String prefix) {
        if (prefix == null) {
            prefix = ShadowConstants.PREFIX; // DEFAULT
        }
        return prefix + value;
    }

    /**
     * 替换 schema
     *
     * @param sql
     * @param key
     * @param dbTypeName
     * @return
     * @throws SQLException
     */
    public static String parseAndReplaceSchema(String sql, String key, String dbTypeName, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {
        sql = sql.replaceAll("<  >", "<>");
        DbType dbType = DbType.of(dbTypeName);
        // new MySQL Parser
        SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, dbTypeName);
        if (parser == null) {
            throw new SQLException("dbType not support" + key + " dbType" + dbTypeName + " sql" + sql);
        }
        // 使用Parser解析生成AST，这里SQLStatement就是AST
        final StringWriter val = new StringWriter();
        try {
            final List<SQLStatement> sqlStatements = parser.parseStatementList();

            for (final SQLStatement sqlStatement : sqlStatements) {
                SQLASTOutputVisitor visitor = SQLUtils.createOutputVisitor(val, dbType);
                SchemaStatVisitor visitor2 = SQLUtils.createSchemaStatVisitor(dbType);
                sqlStatement.accept(visitor2);
                final Map<TableStat.Name, TableStat> map2 = visitor2.getTables();
                Map<String, String> map = new HashMap<String, String>();
                for (Map.Entry<TableStat.Name, TableStat> entry : map2.entrySet()) {
                    String fullTable = StringUtils.replace(entry.getKey().getName(), "\"", "");
                    /**
                     * 过滤掉函数
                     */
                    if (StringUtils.indexOf(fullTable, '(') != -1 && StringUtils.indexOf(fullTable, ')') != -1) {
                        continue;
                    }
                    String table = null, schema = null;
                    final int indexOfDot = StringUtils.indexOf(fullTable, '.');
                    if (indexOfDot == -1) {
                        schema = null;
                        table = fullTable;
                    } else {
                        schema = StringUtils.substring(fullTable, 0, indexOfDot);
                        table = StringUtils.substring(fullTable, indexOfDot + 1);
                    }

                    String shadowSchema = toShadowSchema(schema, shadowDataSourceConfig);
                    String shadowTable = toShadowTable(table, shadowDataSourceConfig);
                    if (StringUtils.isBlank(shadowSchema)) {
                        map.put(fullTable, shadowTable);
                    } else {
                        map.put(fullTable, shadowSchema + '.' + shadowTable);
                        map.put(schema, shadowSchema);
                    }
                }
                visitor.setTableMapping(map);
                sqlStatement.accept(visitor);
            }
        } catch (Throwable e) {
            throw new SQLException("Wrong sql:" + sql, e);
        }

        return val.toString();
    }

    public static String parseAndReplaceTableNames(String sql, String key, String dbTypeName, String midType, ShadowDataSourceConfig shadowDataSourceConfig) throws SQLException {

        sql = sql.replaceAll("<  >", "<>");
        DbType dbType = DbType.of(dbTypeName);
        // // gbase8t 类型的sql如果 sql里又 from dual则直接return
        // if (dbType == DbType.gbase8t && sql.toUpperCase().contains("FROM DUAL")) {
        //     return sql;
        // }
        Map<String, String> mappingTable = shadowDataSourceConfig.getShadowTables();
        if (SqlParser.lowerCase != null && "Y".equals(SqlParser.lowerCase)) {
            Map<String, String> mappingTableLower = new ConcurrentHashMap<String, String>();
            Set<String> keys = mappingTable.keySet();
            for (String tableName : keys) {
                String value = mappingTable.get(tableName);
                mappingTableLower.put(tableName.toLowerCase(), value.toLowerCase());
            }
            mappingTable = mappingTableLower;
            shadowDataSourceConfig.setShadowTables(mappingTableLower);
        }

        // new MySQL Parser
        SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, dbTypeName);
        if (parser == null) {
            throw new SQLException("dbType not support" + key + " dbType" + dbTypeName + " sql" + sql);
        }

        // 使用Parser解析生成AST，这里SQLStatement就是AST
        final StringWriter val = new StringWriter();
        try {
            final List<SQLStatement> sqlStatements = parser.parseStatementList();

            for (final SQLStatement sqlStatement : sqlStatements) {
                SQLASTOutputVisitor visitor = SQLUtils.createOutputVisitor(val, dbType);
                SchemaStatVisitor visitor2 = SQLUtils.createSchemaStatVisitor(dbType);
                sqlStatement.accept(visitor2);
                final Map<TableStat.Name, TableStat> map2 = visitor2.getTables();

                //Set<String> tablesName = visitor.getTables();
                final Map<String, String> additionalTableNames = new HashMap();
                for (final TableStat.Name name : map2.keySet()) {
                    /**
                     * 过滤掉函数
                     */
                    String tableName = name.getName();
                    if (StringUtils.indexOf(tableName, '(') != -1 && StringUtils.indexOf(tableName, ')') != -1) {
                        continue;
                    }
                    for (String mappingName : mappingTable.keySet()) {
                        mappingName = StringUtils.replace(mappingName, "\"", "");
                        String nameTemp = name.getName();
                        String schema = "";
                        String fullTableName = StringUtils.replace(nameTemp, "\"", "");
                        if (nameTemp != null && StringUtils.contains(nameTemp, ".")) {
                            schema = StringUtils.substringBefore(nameTemp, ".");
                            nameTemp = StringUtils.substringAfter(nameTemp, ".");
                        }

                        if (StringUtils.indexOf(schema, "\"") != -1) {
                            schema = StringUtils.replace(schema, "\"", "");
                        }
                        if (StringUtils.indexOf(nameTemp, "\"") != -1) {
                            nameTemp = StringUtils.replace(nameTemp, "\"", "");
                        }

                        /**
                         * 如果配置的表名与获取到的表名相等，则如果 sql 中有 schema,则将映射表名也添加 schema
                         *   如sql 中的表名为 user或者是 test.user，但是配置的表名为 user
                         *
                         * 如果sql中的表名(带 schema)与映射表名相等，则直接添加映射表名
                         *
                         *   如 sql 中的表名为 test.user,配置的表名也为 test.user
                         */
                        if (StringUtils.equalsIgnoreCase(nameTemp, mappingName)) {
                            String value = mappingTable.get(mappingName);
                            if (StringUtils.isNotBlank(schema)) {
                                // if (dbType.equals(DbType.gbase8t)) {
                                //     additionalTableNames.put(schema + "." + nameTemp, schema + ":" + value);
                                // } else {
                                    additionalTableNames.put(schema + "." + nameTemp, schema + "." + value);
                                // }
                            } else {
                                additionalTableNames.put(nameTemp, value);
                            }
                        } else if (StringUtils.equalsIgnoreCase(fullTableName, mappingName)) {
                            additionalTableNames.put(fullTableName, mappingName);
                        }
                    }
                }

                if (additionalTableNames.size() > 0) {
                    mappingTable.putAll(additionalTableNames);
                }

                visitor.setTableMapping(mappingTable);
                sqlStatement.accept(visitor);
            }
        } catch (Throwable e) {
            throw new SQLException("Wrong sql:" + sql, e);
        }

        SQLStatementParser parser2 = SQLParserUtils
                .createSQLStatementParser(val.toString(), dbTypeName);
        final List<SQLStatement> sqlStatements2 = parser2.parseStatementList();

        for (final SQLStatement sqlStatement : sqlStatements2) {
            if (sqlStatement instanceof SQLInsertStatement
                    || sqlStatement instanceof SQLUpdateStatement
                    || sqlStatement instanceof SQLDeleteStatement
                    || sqlStatement instanceof SQLAlterTableStatement
                    || sqlStatement instanceof SQLDropTableStatement
                    || sqlStatement instanceof SQLCreateTableStatement
                    || sqlStatement instanceof MySqlRenameTableStatement) {
                SchemaStatVisitor visitor = SQLUtils.createSchemaStatVisitor(dbType);
                sqlStatement.accept(visitor);

                final Map<TableStat.Name, TableStat> map = visitor.getTables();
                for (final TableStat.Name name : map.keySet()) {
                    boolean passThisTable = false;
                    String nameTemp = SQLUtils.normalize(name.getName(), dbType);
                    if (nameTemp != null && StringUtils.contains(nameTemp, ".")) {
                        nameTemp = StringUtils.substringAfter(nameTemp, ".");
                    }

                    if ("DUAL".equalsIgnoreCase(nameTemp)) {//dual table no need pt table
                        passThisTable = true;
                    } else {
                        for (final String mappingname : mappingTable.values()) {
                            if (StringUtils.equalsIgnoreCase(nameTemp, mappingname)) {
                                passThisTable = true;
                            }
                        }
                    }

                    if (!passThisTable) {
                        String url = key;
                        if (url.indexOf('|') != -1) {
                            url = url.substring(0, url.indexOf('|'));
                        }

                        int idx = key.lastIndexOf('|');
                        String userName = idx > 0 ? key.substring(idx + 1) : "未知";

                        throw new SQLException(String.format(
                                "The business table [%s] doesn't has shadow mapping table! url:%s, table:%s, "
                                        + "driverClassName:%s, dbType:%s, username:%s, 中间件类型:%s, [sql] %s [new sql] %s",
                                name.getName(), url, name.getName(), getDriverClassName(url), dbType, userName, midType, sql, val));
                    }
                }
            }
        }
        return val.toString();
    }

    private static String getDriverClassName(String url) {
        try {
            return JdbcUtils.getDriverClassName(url);
        } catch (SQLException e) {
            return "unknow";
        }
    }

}
