
package io.github.hyfsy.frame.database.mbp;

import java.util.List;

public class DbContextProviderAdapter implements DbContextProvider {

    @Override
    public Long getGlobalUniqueId() {
        return null;
    }

    @Override
    public Long getLoginUserId() {
        return null;
    }

    @Override
    public Long getLoginUserOrganizationId() {
        return null;
    }

    @Override
    public List<Long> getLoginUserDataPermissionOrganizationIds() {
        return null;
    }

    @Override
    public Long getLoginUserTenantId() {
        return null;
    }
}
