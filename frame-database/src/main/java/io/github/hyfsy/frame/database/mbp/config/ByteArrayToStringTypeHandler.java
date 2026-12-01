
package io.github.hyfsy.frame.database.mbp.config;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * uuid类型处理
 */
@MappedJdbcTypes(JdbcType.BINARY)
@MappedTypes(String.class)
public class ByteArrayToStringTypeHandler extends BaseTypeHandler<String> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType)
        throws SQLException {
        ps.setBytes(i, stringToBytes(parameter));
    }

    @Override
    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return bytesToString(rs.getBytes(columnName));
    }

    @Override
    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return bytesToString(rs.getBytes(columnIndex));
    }

    @Override
    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return bytesToString(cs.getBytes(columnIndex));
    }

    private static String bytesToString(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        if (bytes.length != 16) {
            throw new IllegalArgumentException("Invalid UUID byte[]");
        }
        long msb = 0;
        long lsb = 0;
        for (int i = 0; i < 8; i++) {
            msb = (msb << 8) | (bytes[i] & 0xff);
        }
        for (int i = 8; i < 16; i++) {
            lsb = (lsb << 8) | (bytes[i] & 0xff);
        }
        return new UUID(msb, lsb).toString();
    }

    private static byte[] stringToBytes(String uuid) {
        if (uuid == null) {
            return null;
        }
        ByteArrayOutputStream ba = new ByteArrayOutputStream(16);
        DataOutputStream da = new DataOutputStream(ba);

        UUID uuidObj = UUID.fromString(uuid);
        try {
            da.writeLong(uuidObj.getMostSignificantBits());
            da.writeLong(uuidObj.getLeastSignificantBits());
        } catch (IOException e) {
            throw new RuntimeException("Can't happen", e);
        }
        return ba.toByteArray();
    }
}
