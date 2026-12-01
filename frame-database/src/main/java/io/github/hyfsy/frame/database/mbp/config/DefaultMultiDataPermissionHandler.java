
package io.github.hyfsy.frame.database.mbp.config;

import java.util.List;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.ExceptionUtils;
import io.github.hyfsy.frame.database.mbp.compatible.copy.handler.MultiDataPermissionHandler;
import io.github.hyfsy.frame.database.mbp.compatible.copy.parser.JsqlParserGlobal;
import io.github.hyfsy.frame.database.mbp.DbConstants;
import io.github.hyfsy.frame.database.mbp.DbContextProvider;

import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.schema.Table;

public class DefaultMultiDataPermissionHandler implements MultiDataPermissionHandler {

    private final DbContextProvider dbContextProvider;

    private static final Expression NO_DATA_PERMISSION_CONDITION;

    static {
        try {
            // 默认什么也查不出
            NO_DATA_PERMISSION_CONDITION = JsqlParserGlobal.parseCondition("1 = 2");
        } catch (JSQLParserException e) {
            throw ExceptionUtils.mpe("Can't happen", e);
        }
    }

    private final List<String> supportTables;

    public DefaultMultiDataPermissionHandler(DbContextProvider dbContextProvider, List<String> supportTables) {
        this.dbContextProvider = dbContextProvider;
        this.supportTables = supportTables;
    }

    @Override
    public Expression getSqlSegment(Table table, Expression where, String mappedStatementId) {
        String name = table.getName();
        if (!supportTables.contains(name)) {
            return null;
        }

        List<Long> organizationIds = dbContextProvider.getLoginUserDataPermissionOrganizationIds();
        if (CollectionUtils.isEmpty(organizationIds)) {
            return NO_DATA_PERMISSION_CONDITION;
        }

        String condition = String.format("%s in (%s)", DbConstants.ORGANIZATION_ID,
            organizationIds.stream().map(String::valueOf).collect(Collectors.joining(",")));

        try {
            return JsqlParserGlobal.parseCondition(condition);
        } catch (JSQLParserException e) {
            throw ExceptionUtils.mpe(String.format(
                "Failed to parse data permission condition sql, mappedStatementId: %s, table: %s, condition: %s",
                mappedStatementId, table.getName() + "." + table.getAlias(), condition), e);
        }
    }
}
