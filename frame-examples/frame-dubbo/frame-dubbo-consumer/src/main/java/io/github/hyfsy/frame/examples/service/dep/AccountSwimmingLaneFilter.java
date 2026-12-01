
package io.github.hyfsy.frame.examples.service.dep;

import java.util.*;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneConfig;
import io.github.hyfsy.frame.core.route.governance.swimminglane.SwimmingLaneFilter;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * 逻辑和泳道冲突，放这边过滤，避免后续的逻辑
 */
public class AccountSwimmingLaneFilter implements SwimmingLaneFilter {

    @Override
    public boolean doFilter(String serviceId, SwimmingLaneConfig swimmingLaneConfig, List<Server> servers,
                            FilterChain chain) {

        String account = getAccountFromToken();

        // 先获取存在account的服务
        List<Server> matchedServers = filterByAccount(servers, account);

        // 无匹配account的服务
        if (CollectionUtils.isEmpty(matchedServers)) {
            return chain.doFilter(serviceId, swimmingLaneConfig, servers);
        }

        servers.retainAll(matchedServers);
        return true;
    }

    private String getAccountFromToken() {
        // TODO
        return null;
    }

    private List<Server> filterByAccount(List<Server> servers, String account) {
        List<Server> matchedServers = new ArrayList<>();
        for (Server server : servers) {
            if (!StringUtils.hasText(account)) {
                continue;
            }

            Set<String> metadataAccounts = getAccountsFromMetadata(server);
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

    private List<Server> filterByBase(List<Server> servers) {
        List<Server> matchedServers = new ArrayList<>();
        for (Server server : servers) {
            Set<String> accounts = getAccountsFromMetadata(server);
            if (CollectionUtils.isEmpty(accounts)) {
                matchedServers.add(server);
            }
        }
        return matchedServers;
    }

    private Set<String> getAccountsFromMetadata(Server server) {
        Map<String, String> metadata = server.getMetadata();
        if (CollectionUtils.isEmpty(metadata)) {
            return Collections.emptySet();
        }

        String account = metadata.get(AccountRouteConstant.METADATA_KEY_ACCOUNT);
        return StringUtils.commaDelimitedListToSet(account);
    }
}
