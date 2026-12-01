
package io.github.hyfsy.frame.core.route.governance.removal;

import io.github.hyfsy.frame.core.route.Server;

// TODO
public class SentinelRemovalStrategy implements RemovalStrategy {

    @Override
    public boolean needRemove(String serviceId, Server server) {
        return false;
    }
}
