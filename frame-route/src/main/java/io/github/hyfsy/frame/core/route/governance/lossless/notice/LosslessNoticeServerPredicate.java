
package io.github.hyfsy.frame.core.route.governance.lossless.notice;

import java.util.List;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ServerPredicate;

public class LosslessNoticeServerPredicate implements ServerPredicate {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeServerPredicate(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public List<Server> filter(String serviceId, List<Server> servers) {
        return losslessNoticeService.filterServers(serviceId, servers);
    }
}
