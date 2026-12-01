
package io.github.hyfsy.frame.core.route.governance.removal;

import io.github.hyfsy.frame.core.route.Server;

public class DefaultRemovalStrategy implements RemovalStrategy {

    @Override
    public boolean needRemove(String serviceId, Server server) {
        return false;
    }
}
