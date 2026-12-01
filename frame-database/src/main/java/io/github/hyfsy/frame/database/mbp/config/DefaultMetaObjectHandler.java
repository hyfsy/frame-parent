
package io.github.hyfsy.frame.database.mbp.config;

import java.util.Date;

import org.apache.ibatis.reflection.MetaObject;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import io.github.hyfsy.frame.database.mbp.DbContextProvider;

public class DefaultMetaObjectHandler implements MetaObjectHandler {

    private final DbContextProvider dbContextProvider;

    public DefaultMetaObjectHandler(DbContextProvider dbContextProvider) {
        this.dbContextProvider = dbContextProvider;
    }

    @Override
    public void insertFill(MetaObject metaObject) {

        Long id = dbContextProvider.getGlobalUniqueId();
        Long userId = dbContextProvider.getLoginUserId();
        Long organizationId = dbContextProvider.getLoginUserOrganizationId();
        Long tenantId = dbContextProvider.getLoginUserTenantId();
        Date timestamp = now();

        fillIfNotSet(metaObject, "id", id);
        // fillIfNotSet(metaObject, "uuid", UUID.randomUUID().toString());
        fillIfNotSet(metaObject, "creatorId", userId);
        fillIfNotSet(metaObject, "modifierId", userId);
        fillIfNotSet(metaObject, "createdTimestamp", timestamp);
        fillIfNotSet(metaObject, "modifiedTimestamp", timestamp);
        fillIfNotSet(metaObject, "organizationId", organizationId);
        fillIfNotSet(metaObject, "tenantId", tenantId);
        fillIfNotSet(metaObject, "revision", 1);
        fillIfNotSet(metaObject, "deleted", Boolean.FALSE);
    }

    @Override
    public void updateFill(MetaObject metaObject) {

        Long userId = dbContextProvider.getLoginUserId();
        Date timestamp = now();

        fillIfNotSet(metaObject, "modifierId", userId);
        fillIfNotSet(metaObject, "modifiedTimestamp", timestamp);
    }

    private void fillIfNotSet(MetaObject metaObject, String fieldName, Object defaultValue) {
        if (defaultValue == null) {
            return; // 无默认值则不设置
        }
        Object val = getFieldValByName(fieldName, metaObject);
        // 以实体设置的结果优先
        if (val == null) {
            setFieldValByName(fieldName, defaultValue, metaObject);
        }
    }

    private Date now() {
        return new Date();
    }
}
