
package io.github.hyfsy.frame.database.mbp.config;

import java.util.List;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import io.github.hyfsy.frame.database.mbp.compatible.copy.handler.TenantLineHandler;
import io.github.hyfsy.frame.database.mbp.DbConstants;
import io.github.hyfsy.frame.database.mbp.DbContextProvider;

import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.schema.Column;

public class DefaultTenantLineHandler implements TenantLineHandler {

    private final DbContextProvider dbContextProvider;
    private final List<String> ignoreTables;

    public DefaultTenantLineHandler(DbContextProvider dbContextProvider, List<String> ignoreTables) {
        this.ignoreTables = ignoreTables;
        this.dbContextProvider = dbContextProvider;
    }

    @Override
    public Expression getTenantId() {
        // TODO cache
        Long tenantId = dbContextProvider.getLoginUserTenantId();
        if (tenantId == null) {
            return new LongValue(-1);
        }
        return new LongValue(tenantId);
    }

    @Override
    public String getTenantIdColumn() {
        return DbConstants.TENANT_ID;
    }

    @Override
    public boolean ignoreTable(String tableName) {
        if (CollectionUtils.isEmpty(ignoreTables)) {
            return true;
        }
        return !ignoreTables.contains(tableName);
    }

    @Override
    public boolean ignoreInsert(List<Column> columns, String tenantIdColumn) {
        return TenantLineHandler.super.ignoreInsert(columns, tenantIdColumn);
    }
}
