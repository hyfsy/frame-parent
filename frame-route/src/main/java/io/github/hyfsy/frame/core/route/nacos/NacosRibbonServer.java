
package io.github.hyfsy.frame.core.route.nacos;

import com.alibaba.cloud.nacos.ribbon.NacosServer;
import io.github.hyfsy.frame.core.route.ribbon.RibbonServer;
import com.netflix.loadbalancer.Server;

import java.util.HashMap;
import java.util.Map;

public class NacosRibbonServer extends RibbonServer {
    public NacosRibbonServer(Server server) {
        super(server);
    }

    @Override
    public Map<String, String> getMetadata() {
        if (server instanceof NacosServer) {
            return ((NacosServer)server).getMetadata();
        }
        return new HashMap<>();
    }
}
