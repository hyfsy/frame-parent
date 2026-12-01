
package io.github.hyfsy.frame.core.route.ribbon;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;
import org.springframework.cloud.netflix.ribbon.PropertiesFactory;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.util.CollectionUtils;

import com.netflix.client.config.IClientConfig;
import com.netflix.loadbalancer.*;

public class GovernanceLoadBalancerRule extends AbstractLoadBalancerRule {

    private final Map<String, IRule> originalRuleMap = new ConcurrentHashMap<>();

    private ServerChooser serverChooser = new RoundRobinServerChooser();

    private final ServerPredicateManager serverPredicateManager;
    private final RibbonServerWrapper    ribbonServerWrapper;
    private final SpringClientFactory springClientFactory;
    private final PropertiesFactory propertiesFactory;

    // for ZoneAwareLoadBalancer#cloneRule
    public GovernanceLoadBalancerRule() {
        this.serverPredicateManager = null;
        this.ribbonServerWrapper = null;
        this.springClientFactory = null;
        this.propertiesFactory = null;
    }

    public GovernanceLoadBalancerRule(ServerPredicateManager serverPredicateManager,
        RibbonServerWrapper ribbonServerWrapper, SpringClientFactory springClientFactory,
        PropertiesFactory propertiesFactory) {
        this.serverPredicateManager = serverPredicateManager;
        this.ribbonServerWrapper = ribbonServerWrapper;
        this.springClientFactory = springClientFactory;
        this.propertiesFactory = propertiesFactory;
    }

    @Override
    public void initWithNiwsConfig(IClientConfig iClientConfig) {}

    @Override
    public Server choose(Object key) {
        DynamicServerListLoadBalancer loadBalancer = (DynamicServerListLoadBalancer)getLoadBalancer();
        String serviceId = loadBalancer.getName();

        if (serverPredicateManager == null) {
            // 无路由配置
            // if (!filtered) {
            return getOriginalRule(serviceId).choose(key);
            // }
        }

        List<io.github.hyfsy.frame.core.route.Server> servers = wrap(loadBalancer.getReachableServers());
        servers = serverPredicateManager.filter(serviceId, servers);
        List<Server> availableServers = unwrap(servers);
        if (CollectionUtils.isEmpty(availableServers)) {
            return null;
        }
        return serverChooser.choose(availableServers);
    }

    public ServerChooser getServerChooser() {
        return serverChooser;
    }

    public void setServerChooser(ServerChooser serverChooser) {
        this.serverChooser = serverChooser;
    }

    private IRule getOriginalRule(String serviceId) {
        originalRuleMap.computeIfAbsent(serviceId, k -> {
            IClientConfig config = springClientFactory.getClientConfig(serviceId);
            if (this.propertiesFactory.isSet(IRule.class, serviceId)) {
                return this.propertiesFactory.get(IRule.class, config, serviceId);
            }

            ZoneAvoidanceRule rule = new ZoneAvoidanceRule();
            rule.initWithNiwsConfig(config);
            rule.setLoadBalancer(springClientFactory.getLoadBalancer(serviceId));
            return rule;
        });
        return originalRuleMap.get(serviceId);
    }

    private List<io.github.hyfsy.frame.core.route.Server> wrap(List<Server> servers) {
        return servers.stream().map(ribbonServerWrapper::wrap).collect(Collectors.toList());
    }

    private List<Server> unwrap(List<io.github.hyfsy.frame.core.route.Server> servers) {
        return servers.stream().map(ribbonServerWrapper::unwrap).collect(Collectors.toList());
    }

    public interface ServerChooser {
        Server choose(List<Server> servers);
    }

    public static class RoundRobinServerChooser implements ServerChooser {
        private final AtomicInteger nextIndex = new AtomicInteger();

        @Override
        public Server choose(List<Server> servers) {
            int modulo = servers.size();
            for (;;) {
                int current = nextIndex.get();
                int next = (current + 1) % modulo;
                if (nextIndex.compareAndSet(current, next) && current < modulo)
                    return servers.get(next);
            }
        }
    }
}
