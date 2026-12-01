
package io.github.hyfsy.frame.core.route.governance.removal;

import io.github.hyfsy.frame.core.route.Server;

public interface RemovalStrategy {

    boolean needRemove(String serviceId, Server server);

}
