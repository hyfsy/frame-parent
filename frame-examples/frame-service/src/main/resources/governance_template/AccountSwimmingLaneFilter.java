
package io.github.hyfsy.common.route;

import io.github.hyfsy.common.utility.JwtUtil;
import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneFilter;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * 逻辑和泳道冲突，放这边过滤，避免后续的逻辑
 */
public class AccountSwimmingLaneFilter implements SwimmingLaneFilter {

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
                            FilterChain chain) {

        String account = getAccount();

        // 先获取存在account的服务
        List<Server> matchedServers = filterByAccount(servers, account);

        // 没找到对应account服务的情况
        if (CollectionUtils.isEmpty(matchedServers)) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }

        servers.retainAll(matchedServers);
        return true;
    }

    private String getAccount() {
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
            try {
                Claims claims = JwtUtil.parseJWT(token, 0);
                return (String) claims.get(ACCOUNT_KEY);
            } catch (Exception ignored) {
            }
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

    private List<Server> filterByAccount(List<Server> servers, String account) {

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
}
