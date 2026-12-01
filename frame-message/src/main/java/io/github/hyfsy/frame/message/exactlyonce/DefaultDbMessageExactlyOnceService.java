
package io.github.hyfsy.frame.message.exactlyonce;

import org.springframework.jdbc.core.JdbcTemplate;

public class DefaultDbMessageExactlyOnceService extends AbstractDbMessageExactlyOnceService {

    public DefaultDbMessageExactlyOnceService(JdbcTemplate jt) {
        super(jt);
    }

    @Override
    protected String getQuerySql() {
        return "select c_message_id, c_created_timestamp, c_modified_timestamp, c_is_deleted from t_message_exactly_once where c_message_id = ?";
    }

    @Override
    protected String getInsertSql() {
        return "insert into t_message_exactly_once (c_message_id, c_created_timestamp, c_modified_timestamp, c_is_deleted) values (?, ?, ?, ?)";
    }

    @Override
    protected String getCleanSql() {
        // return "delete from t_message_exactly_once where c_is_deleted = 1 and c_modified_timestamp < ?";
        return "delete from t_message_exactly_once where c_modified_timestamp < ?";
    }

}
