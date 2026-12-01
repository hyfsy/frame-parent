package io.github.hyfsy.frame.core.route.governance.swimminglane.api.incurbate;

import io.github.hyfsy.frame.core.route.RouteConstant;
import io.github.hyfsy.frame.core.route.Server;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

public class ServerFilters {

    public static List<Server> filterServerByTagAndFallbackToBase(List<Server> servers, String tag) {
        List<Server> tagServers = filterServerByTag(servers, tag);
        if (CollectionUtils.isEmpty(tagServers) && !TagConstants.isBaseTag(tag)) {
            tagServers = filterServerByBase(servers);
        }
        return tagServers;
    }

    public static List<Server> filterServerByTag(List<Server> servers, String tag) {
        tag = TagConstants.isBaseTag(tag) ? TagConstants.BASE : tag;
        List<Server> matchServers = new ArrayList<>();
        for (Server server : servers) {
            String serverTag = server.getMetadata().get(RouteConstant.TAG);
            serverTag = TagConstants.isBaseTag(serverTag) ? TagConstants.BASE : serverTag;
            if (tag.equals(serverTag)) {
                matchServers.add(server);
            }
        }
        return matchServers;
    }

    public static List<Server> filterServerByBase(List<Server> servers) {
        if (!CollectionUtils.isEmpty(servers) && AppInfo.isDegradeToBaseline()) {
            servers = filterServerByTag(servers, TagConstants.BASE);
        }
        return servers;
    }
}
