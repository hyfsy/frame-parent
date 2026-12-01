
package io.github.hyfsy.frame.examples.service.dep;

import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;
import io.github.hyfsy.frame.core.route.web.RequestContextProvider;

@Deprecated
public class AccountServerPredicate implements ServerPredicate {

    @Autowired
    private RequestContextProvider requestContextProvider;

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {

        String account = getAccountFromToken();

        // 先获取存在account的服务
        List<Server> matchedServers = filterByAccount(servers, account);

        // 没找到任何服务的情况，默认选择基线服务，此处删除其他用户的信息
        if (CollectionUtils.isEmpty(matchedServers)) {
            matchedServers = filterByBase(servers);
        }

        return matchedServers;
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
