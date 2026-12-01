
package io.github.hyfsy.frame.core.route.ribbon;

import io.github.hyfsy.frame.core.route.Server;

public class DefaultRibbonServerWrapper implements RibbonServerWrapper {
    @Override
    public Server wrap(com.netflix.loadbalancer.Server server) {
        return new RibbonServer(server);
    }

    @Override
    public com.netflix.loadbalancer.Server unwrap(Server server) {
        return ((RibbonServer)server).getOriginServer();
    }
}
