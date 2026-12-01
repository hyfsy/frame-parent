
package io.github.hyfsy.frame.message.transaction.table.persistence;

import java.sql.Connection;

import javax.sql.DataSource;

import io.github.hyfsy.frame.message.Loggers;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceUtils;
import org.springframework.util.StringUtils;

public class DefaultDbMessagePersistentService extends AbstractDbMessagePersistentService { // implements EnvironmentAware {

    // private final JdbcTemplate jdbcTemplate;

    public DefaultDbMessagePersistentService(JdbcTemplate jt, String appName) {
        super(jt, appName);
        // this.jdbcTemplate = jt;
    }

    protected String getInsertSql() {
        // String schemaPrefix = ShardingSphereJdbcSchemaProvider.getSchemaPrefix(jdbcTemplate.getDataSource());
        return "insert into " // + schemaPrefix
            + "t_message_transaction (c_id, c_type, c_content, c_content_type, c_headers, c_status, c_ex, c_service, c_retry_time, c_send_type, c_ext, c_trace_id, c_creator_id , c_created_timestamp , c_modifier_id , c_modified_timestamp , c_revision , c_is_deleted) values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    }

    protected String getListSql() {
        return "select c_id, c_revision from t_message_transaction where c_service = ? and c_status = ?";
    }

    protected String getTryLockSql() {
        return "update t_message_transaction set c_status = ?, c_revision = ? where c_id = ? and c_status = ? and c_revision = ?";
    }

    protected String getQuerySql() {
        return "select c_content, c_content_type, c_headers, c_type, c_retry_time from t_message_transaction where c_id = ?";
    }

    protected String getAckSql() {
        return "update t_message_transaction set c_status = ?, c_modified_timestamp = ?, c_is_deleted = true where c_id = ?";
    }

    protected String getNackSql() {
        return "update t_message_transaction set c_status = ?, c_ex = ?, c_retry_time = c_retry_time + 1, c_modified_timestamp = ? where c_id = ?";
    }

    protected String getRejectSql() {
        return getNackSql();
    }

    protected String getCleanSql() {
        return "delete from t_message_transaction where c_is_deleted = true and c_modified_timestamp < ?";
    }

    // @Override
    // public void setEnvironment(Environment environment) {
    //     ShardingSphereJdbcSchemaProvider
    //         .init(environment.getProperty(FrameConstants.PROPERTY_PREFIX + ".message.transaction.table.db.schema"));
    // }

    /**
     * ShardingSphere-JDBC 低版本bug，insert获取返回的主键，需要显示指定表的schema
     */
    private static class ShardingSphereJdbcSchemaProvider {

        private static volatile String schema;
        private static volatile boolean initialized = false;

        public static void init(String schema) {
            ShardingSphereJdbcSchemaProvider.schema = schema;
        }

        public static boolean inited() {
            return schema != null && !schema.isEmpty() || initialized;
        }

        public static String getSchemaPrefix(DataSource dataSource) {
            if (!inited()) {
                init(loadDefaultSchema(dataSource));
                initialized = true;
            }
            return schema == null || schema.isEmpty() ? "" : schema + ".";
        }

        private static String loadDefaultSchema(DataSource dataSource) {
            if (dataSource == null) {
                return "";
            }
            Connection connection = null;
            try {
                connection = DataSourceUtils.getConnection(dataSource);
                String url = connection.getMetaData().getURL();
                String schemaKey = "currentSchema=";
                int schemaIdx = url.indexOf(schemaKey);
                if (schemaIdx < 0) {
                    schemaKey = "schema=";
                    schemaIdx = url.indexOf(schemaKey);
                }

                if (schemaIdx >= 0) {
                    int nextParameterIdx = url.indexOf("&", schemaIdx);
                    int schemaEndIdx = nextParameterIdx > 0 ? nextParameterIdx : url.length();
                    // 考虑有些数据库可以配置多个的情况（如pg），选择第一个
                    String schemas = url.substring(schemaIdx + schemaKey.length(), schemaEndIdx);
                    String[] schemaArray = schemas.split(",");
                    if (schemaArray.length > 0) {
                        String schema = schemaArray[0];
                        if (StringUtils.hasText(schema)) {
                            return schema.trim();
                        }
                    }
                }
            } catch (Exception e) {
                Loggers.MESSAGE.warn("DataSource schema load failed", e);
            } finally {
                DataSourceUtils.releaseConnection(connection, dataSource);
            }
            return "";
        }
    }
}
