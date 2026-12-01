
package io.github.hyfsy.frame.message.transaction.table.persistence;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.jdbc.core.ResultSetExtractor;

import io.github.hyfsy.frame.message.transaction.table.MessageIdentification;
import io.github.hyfsy.frame.message.transaction.table.MessagePersistenceException;
import io.github.hyfsy.frame.message.transaction.table.TransactionMessage;

public abstract class AbstractDbMessagePersistentService implements MessagePersistentService {

    private final JdbcTemplate jt;
    private final String appName;

    public AbstractDbMessagePersistentService(JdbcTemplate jt, String appName) {
        this.jt = jt;
        this.appName = appName;
    }

    @Override
    public MessageIdentification insert(TransactionMessage transactionMessage) {

        jt.update(new PreparedStatementCreator() {
            @Override
            public PreparedStatement createPreparedStatement(Connection connection) throws SQLException {

                int i = 0;
                PreparedStatement ps = connection.prepareStatement(getInsertSql());
                ps.setLong(++i, transactionMessage.getId());
                ps.setString(++i, transactionMessage.getType());
                ps.setString(++i, transactionMessage.getContent());
                ps.setString(++i, transactionMessage.getContentType());
                ps.setString(++i, transactionMessage.getHeaders());
                ps.setInt(++i, transactionMessage.getStatus());
                ps.setString(++i, transactionMessage.getEx());
                ps.setString(++i, transactionMessage.getService());
                ps.setInt(++i, transactionMessage.getRetryTime());
                ps.setString(++i, transactionMessage.getSendType());
                ps.setString(++i, transactionMessage.getExt());
                ps.setObject(++i, transactionMessage.getTraceId()); // setLong
                ps.setObject(++i, transactionMessage.getCreatorId()); // setLong
                ps.setTimestamp(++i, new Timestamp(transactionMessage.getCreatedTimestamp().getTime()));
                ps.setObject(++i, transactionMessage.getModifierId()); // setLong
                ps.setTimestamp(++i, new Timestamp(transactionMessage.getModifiedTimestamp().getTime()));
                ps.setInt(++i, transactionMessage.getRevision());
                ps.setBoolean(++i, transactionMessage.getDeleted());
                return ps;
            }
        });

        Long id = transactionMessage.getId();
        if (id == null) {
            throw new MessagePersistenceException("Failed to insert message: " + transactionMessage);
        }
        return new MessageIdentification(id, transactionMessage.getRevision());
    }

    @Override
    public List<MessageIdentification> list() {
        List<MessageIdentification> messageIdentifications = jt.query(getListSql(),
            new Object[] {appName, TransactionMessage.Status.WAIT_SEND}, new ResultSetExtractor<List<MessageIdentification>>() {
                @Override
                public List<MessageIdentification> extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<MessageIdentification> list = new ArrayList<>();
                    while (rs.next()) {
                        int i = 0;
                        list.add(new MessageIdentification(rs.getLong(++i), rs.getInt(++i)));
                    }
                    return list;
                }
            });
        return messageIdentifications;
    }

    @Override
    public boolean tryLock(MessageIdentification messageIdentification) {
        int updated = jt.update(getTryLockSql(), TransactionMessage.Status.SENDING, messageIdentification.getRevision() + 1,
            messageIdentification.getId(), TransactionMessage.Status.WAIT_SEND, messageIdentification.getRevision());
        return updated != 0;
    }

    @Override
    public TransactionMessage query(Long id) {
        TransactionMessage msg = jt.query(getQuerySql(), new Object[] {id}, new ResultSetExtractor<TransactionMessage>() {
            @Override
            public TransactionMessage extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    int i = 0;
                    TransactionMessage transactionMessage = new TransactionMessage();
                    transactionMessage.setContent(rs.getString(++i));
                    transactionMessage.setContentType(rs.getString(++i));
                    transactionMessage.setHeaders(rs.getString(++i));
                    transactionMessage.setType(rs.getString(++i));
                    transactionMessage.setRetryTime(rs.getInt(++i));
                    return transactionMessage;
                }
                return null;
            }
        });
        return msg;
    }

    @Override
    public void ack(Long id) {
        jt.update(getAckSql(), TransactionMessage.Status.SUCCEED, new Timestamp(System.currentTimeMillis()), id);
    }

    @Override
    public void nack(Long id, String reason) {
        jt.update(getNackSql(), TransactionMessage.Status.WAIT_SEND, reason, new Timestamp(System.currentTimeMillis()), id);
    }

    @Override
    public void reject(Long id, String reason) {
        jt.update(getRejectSql(), TransactionMessage.Status.FAILED, reason, new Timestamp(System.currentTimeMillis()), id);
    }

    @Override
    public void clean(Date expireDate) {
        jt.update(getCleanSql(), expireDate);
    }

    protected abstract String getInsertSql();

    protected abstract String getListSql();

    protected abstract String getTryLockSql();

    protected abstract String getQuerySql();

    protected abstract String getAckSql();

    protected abstract String getNackSql();

    protected abstract String getRejectSql();

    protected abstract String getCleanSql();
}
