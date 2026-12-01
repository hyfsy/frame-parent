
package io.github.hyfsy.frame.core.route.discovery.client;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;

import io.github.hyfsy.frame.core.route.Server;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.cloud.client.ServiceInstance;

import io.github.hyfsy.frame.core.route.governance.ServerPredicateManager;

public class RouteServiceInstanceFilter {

    @Resource
    private ObjectProvider<ServerPredicateManager> serverPredicateManagerObjectProvider;

    @SuppressWarnings({"rawtypes", "unchecked"})
    public List<ServiceInstance> filter(String serviceId, List<ServiceInstance> instances) {
        ServerPredicateManager serverPredicateManager = serverPredicateManagerObjectProvider.getIfAvailable();
        if (serverPredicateManager != null) {
            List<ServiceInstanceAdapter> servers =
                instances.stream().map(ServiceInstanceAdapter::new).collect(Collectors.toList());
            servers = serverPredicateManager.filter(serviceId, (List)servers); // 泛型原始类型无法判断多态情况
            instances = servers.stream().map(ServiceInstanceAdapter::getServiceInstance).collect(Collectors.toList());
        }
        return instances;
    }

    private static class ServiceInstanceAdapter implements Server {

        private final ServiceInstance serviceInstance;

        public ServiceInstanceAdapter(ServiceInstance serviceInstance) {
            this.serviceInstance = serviceInstance;
        }

        @Override
        public Map<String, String> getMetadata() {
            return serviceInstance.getMetadata();
        }

        @Override
        public String getHost() {
            return serviceInstance.getHost();
        }

        @Override
        public int getPort() {
            return serviceInstance.getPort();
        }

        public ServiceInstance getServiceInstance() {
            return serviceInstance;
        }
    }
}
