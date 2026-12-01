
package io.github.hyfsy.frame.database.mbp;

import java.util.List;

public interface DbContextProvider {

    Long getGlobalUniqueId();

    Long getLoginUserId();

    Long getLoginUserOrganizationId();

    List<Long> getLoginUserDataPermissionOrganizationIds();

    Long getLoginUserTenantId();

}
