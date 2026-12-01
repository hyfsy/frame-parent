
package io.github.hyfsy.frame.core.i18n.jdbc;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcMessageServiceImpl implements JdbcMessageService {

    private String selectSql = "select %s as id, %s as locale, %s as type, %s as code, %s as message from %s";
    private String listByLocaleAndTypeSql = selectSql + " where %s = ? and %s = ?";
    private String getByIdSql = selectSql + " where %s = ?";
    private String getMessageSql = selectSql + " where %s = ? and %s = ? and %s = ?";
    private String insertSql = "insert into %s (%s, %s, %s, %s, %s) values (?, ?, ?, ?, ?)";
    private String updateSql = "update %s set %s = ?, %s = ?, %s = ?, %s = ? where %s = ?";
    private String deleteByIdSql = "delete from %s where %s = ?";

    private final JdbcTemplate jdbcTemplate;

    public JdbcMessageServiceImpl(JdbcTemplate jdbcTemplate, JdbcI18NProperties jdbcI18NProperties) {
        this.jdbcTemplate = jdbcTemplate;
        String table = jdbcI18NProperties.getTable();
        String id = jdbcI18NProperties.getId();
        String locale = jdbcI18NProperties.getLocale();
        String type = jdbcI18NProperties.getType();
        String code = jdbcI18NProperties.getCode();
        String message = jdbcI18NProperties.getMessage();
        this.selectSql = String.format(this.selectSql, id, locale, type, code, message, table);
        this.listByLocaleAndTypeSql =
            String.format(this.listByLocaleAndTypeSql, id, locale, type, code, message, table, locale, type);
        this.getByIdSql = String.format(this.getByIdSql, id, locale, type, code, message, table, id);
        this.getMessageSql =
            String.format(this.getMessageSql, id, locale, type, code, message, table, locale, type, code);
        this.insertSql = String.format(this.insertSql, table, id, locale, type, code, message);
        this.updateSql = String.format(this.updateSql, table, locale, type, code, message, id);
        this.deleteByIdSql = String.format(this.deleteByIdSql, table, id);
    }

    @Override
    public List<MessagePO> listMessages() {
        return jdbcTemplate.query(selectSql, createRowMapper());
    }

    @Override
    public List<MessagePO> listMessages(String locale) {
        return listMessages(locale, null);
    }

    @Override
    public List<MessagePO> listMessages(String locale, String type) {
        return jdbcTemplate.query(listByLocaleAndTypeSql, createRowMapper(), locale, type);
    }

    @Override
    public MessagePO getMessage(Long id) {
        return jdbcTemplate.queryForObject(getByIdSql, createRowMapper(), id);
    }

    @Override
    public MessagePO getMessage(String locale, String type, String code) {
        return jdbcTemplate.queryForObject(getMessageSql, createRowMapper(), locale, type, code);
    }

    @Override
    public int insertMessage(MessagePO messagePO) {
        return jdbcTemplate.update(insertSql, messagePO.getId(), messagePO.getLocale(), messagePO.getType(),
            messagePO.getCode(), messagePO.getMessage());
    }

    @Override
    public int updateMessage(MessagePO messagePO) {
        return jdbcTemplate.update(updateSql, messagePO.getLocale(), messagePO.getType(), messagePO.getCode(),
            messagePO.getMessage(), messagePO.getId());
    }

    @Override
    public int deleteMessage(Long id) {
        return jdbcTemplate.update(deleteByIdSql, id);
    }

    private RowMapper<MessagePO> createRowMapper() {
        return new BeanPropertyRowMapper<>(MessagePO.class);
    }
}
