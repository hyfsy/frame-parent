
package io.github.hyfsy.frame.core.route.ribbon;

import io.github.hyfsy.frame.core.route.Server;

public interface RibbonServerWrapper {
    Server wrap(com.netflix.loadbalancer.Server server);
    com.netflix.loadbalancer.Server unwrap(Server server);
}
