
package io.github.hyfsy.frame.core.route.ribbon;

import io.github.hyfsy.frame.core.route.Server;

import java.util.HashMap;
import java.util.Map;

public class RibbonServer implements Server {

    protected final com.netflix.loadbalancer.Server server;

    public RibbonServer(com.netflix.loadbalancer.Server server) {
        this.server = server;
    }

    public com.netflix.loadbalancer.Server getOriginServer() {
        return server;
    }

    @Override
    public Map<String, String> getMetadata() {
        // TODO not support
        return new HashMap<>();
    }

    @Override
    public String getHost() {
        return server.getHost();
    }

    @Override
    public int getPort() {
        return server.getPort();
    }
}
