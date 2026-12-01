
package io.github.hyfsy.frame.core.route.nacos;

import io.github.hyfsy.frame.core.route.Server;
import io.github.hyfsy.frame.core.route.ribbon.RibbonServerWrapper;

public class NacosRibbonServerWrapper implements RibbonServerWrapper {

    @Override
    public Server wrap(com.netflix.loadbalancer.Server server) {
        return new NacosRibbonServer(server);
    }

    @Override
    public com.netflix.loadbalancer.Server unwrap(Server server) {
        return ((NacosRibbonServer)server).getOriginServer();
    }

}
