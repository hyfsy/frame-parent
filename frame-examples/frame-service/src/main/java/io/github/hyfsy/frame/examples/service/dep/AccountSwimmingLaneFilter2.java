
package io.github.hyfsy.frame.examples.service.dep;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.RouteData;
import io.github.hyfsy.frame.core.route.RouteDataBinder;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.swimminglane.AbstractSwimmingLaneFilter;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

/**
 * 逻辑和泳道冲突，放这边过滤，避免后续的逻辑
 */
public class AccountSwimmingLaneFilter2 extends AbstractSwimmingLaneFilter {

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    protected List<Server> filterServers(String serviceId, SwimmingLaneConfig swimmingLaneConfig,
        List<Server> servers) {
        String account = getAccount();

        if (!StringUtils.hasText(account)) {
            return Collections.emptyList();
        }

        List<Server> matchedServers = new ArrayList<>();
        for (Server server : servers) {

            String accounts = server.getMetadata().get(AccountRouteConstant.METADATA_KEY_ACCOUNT);
            Set<String> metadataAccounts = StringUtils.commaDelimitedListToSet(accounts);
            if (CollectionUtils.isEmpty(metadataAccounts)) {
                continue;
            }

            boolean matched = metadataAccounts.contains(account);
            if (matched) {
                matchedServers.add(server);
            }
        }
        return matchedServers;
    }

    private String getAccount() {
        // 可自行考虑是否需要tag这个优先
        RouteData routeData = RouteDataBinder.getRouteData();
        if (StringUtils.hasText(routeData.getTag())) {
            return routeData.getTag();
        }
        String account = getAccountFromToken(requestContextProvider);
        if (!StringUtils.hasText(account)) {
            account = getAccountFromCookie(requestContextProvider);
        }
        return account;
    }

    public static final String TOKEN_KEY = "token";
    public static final String ACCOUNT_KEY = "account";

    private String getAccountFromToken(RequestContextProvider requestContextProvider) {

        // header
        String token = requestContextProvider.getHeaderFirst(TOKEN_KEY);
        // cookie
        if (!StringUtils.hasText(token)) {
            token = requestContextProvider.getCookieFirst(TOKEN_KEY);
        }
        // parameter
        if (!StringUtils.hasText(token)) {
            token = requestContextProvider.getParameterFirst(TOKEN_KEY);
        }
        if (StringUtils.hasText(token)) {
            // try {
            // Claims claims = JwtUtil.parseJWT(token, 0);
            // return (String)claims.get(ACCOUNT_KEY);
            // } catch (Exception ignored) {
            // }
        }
        return null;
    }

    private String getAccountFromCookie(RequestContextProvider requestContextProvider) {
        // document.cookie="account=xxx;path=/"
        String cookieValue = requestContextProvider.getCookieFirst(ACCOUNT_KEY);
        if (StringUtils.hasText(cookieValue)) {
            return cookieValue;
        }
        return null;
    }

}
