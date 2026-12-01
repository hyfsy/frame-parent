
package io.github.hyfsy.frame.message.exactlyonce;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

public abstract class AbstractDbMessageExactlyOnceService implements MessageExactlyOnceService {

    private final JdbcTemplate jt;

    public AbstractDbMessageExactlyOnceService(JdbcTemplate jt) {
        this.jt = jt;
    }

    @Override
    public ExactlyOnceMessage query(String messageId) {
        ExactlyOnceMessage msg =
            jt.query(getQuerySql(), new Object[] {messageId}, new ResultSetExtractor<ExactlyOnceMessage>() {
                @Override
                public ExactlyOnceMessage extractData(ResultSet rs) throws SQLException, DataAccessException {
                    if (rs.next()) {
                        int i = 0;
                        ExactlyOnceMessage message = new ExactlyOnceMessage();
                        message.setMessageId(rs.getString(++i));
                        message.setCreatedTimestamp(rs.getTimestamp(++i));
                        message.setModifiedTimestamp(rs.getTimestamp(++i));
                        message.setDeleted(rs.getBoolean(++i));
                        return message;
                    }
                    return null;
                }
            });
        return msg;
    }

    @Override
    public boolean consume(String messageId) {
        Timestamp now = new Timestamp(System.currentTimeMillis());
        try {
            return jt.update(getInsertSql(), messageId, now, now, false) > 0;
        } catch (DuplicateKeyException e) {
            return false;
        }
    }

    @Override
    public void clean(Date expireDate) {
        jt.update(getCleanSql(), expireDate);
    }

    protected abstract String getQuerySql();

    protected abstract String getInsertSql();

    protected abstract String getCleanSql();

}
