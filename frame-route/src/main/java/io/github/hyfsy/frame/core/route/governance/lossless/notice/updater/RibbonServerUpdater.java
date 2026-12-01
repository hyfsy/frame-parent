
package io.github.hyfsy.frame.core.route.governance.lossless.notice.updater;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.ServerUpdater;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;

import com.netflix.loadbalancer.DynamicServerListLoadBalancer;
import com.netflix.loadbalancer.ILoadBalancer;

public class RibbonServerUpdater implements ServerUpdater {

    private final SpringClientFactory springClientFactory;

    public RibbonServerUpdater(SpringClientFactory springClientFactory) {
        this.springClientFactory = springClientFactory;
    }

    @Override
    public void update(String serviceId) {
        ILoadBalancer loadBalancer = springClientFactory.getLoadBalancer(serviceId);
        if (loadBalancer instanceof DynamicServerListLoadBalancer) {
            ((DynamicServerListLoadBalancer<?>)loadBalancer).updateListOfServers();
        }
    }
}
