
package io.github.hyfsy.frame.center.api;

import java.net.URI;
import java.util.*;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import javax.annotation.Nullable;
import javax.annotation.Resource;

import io.github.hyfsy.frame.center.common.CallTopology;
import io.github.hyfsy.frame.center.common.CenterSwitcher;
import io.github.hyfsy.frame.center.common.CenterUtil;
import io.github.hyfsy.frame.center.common.TopologyData;
import io.github.hyfsy.frame.center.nacos.NacosBatchHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import com.alibaba.cloud.nacos.discovery.NacosServiceDiscovery;
import com.alibaba.nacos.api.naming.pojo.Instance;

/**
 * @author hyf
 * @since 1.0.0
 */
@Component
public class ServiceBroadcaster {

    private static final Logger LOG = LoggerFactory.getLogger(ServiceBroadcaster.class);

    @Resource
    private DiscoveryClient discoveryClient;
    @Resource
    private CenterSwitcher  switcher;

    private List<ServiceInstance> getServiceInstances(String serviceId) {
        return discoveryClient.getInstances(serviceId);
    }

    private Map<String, List<ServiceInstance>> getServiceInstancesAllCluster(String serviceId) {

        Map<String, List<Instance>> groupInstances = new HashMap<>();
        NacosBatchHelper.set(groupInstances);
        // tag情况，会聚合所有集群的tag，过滤掉无tag的集群，这种情况下仅支持全链路部署
        // @see RouteDiscoveryClient
        List<ServiceInstance> instances = getServiceInstances(serviceId);
        List<URI> instanceURIs = instances.stream().map(ServiceInstance::getUri).collect(Collectors.toList());
        for (List<Instance> groupInstance : groupInstances.values()) {
            Iterator<Instance> iterator = groupInstance.iterator();
            while (iterator.hasNext()) {
                Instance instance = iterator.next();
                URI uri = NacosServiceDiscovery.hostToServiceInstance(instance, serviceId).getUri();
                if (!instanceURIs.contains(uri)) {
                    iterator.remove();
                }
            }
        }

        List<String> emptyClusterNames = new ArrayList<>();
        for (String key : groupInstances.keySet()) {
            List<Instance> groupInstance = groupInstances.get(key);
            if (CollectionUtils.isEmpty(groupInstance)) { // 去除空集群
                emptyClusterNames.add(key);
            }
        }
        for (String key : emptyClusterNames) {
            groupInstances.remove(key);
        }

        Map<String, List<ServiceInstance>> instanceMap = new HashMap<>();
        for (Map.Entry<String, List<Instance>> entry : groupInstances.entrySet()) {
            String key = entry.getKey();
            List<Instance> instanceList = entry.getValue();
            List<ServiceInstance> serviceInstances = NacosServiceDiscovery.hostToServiceInstanceList(instanceList, serviceId);
            instanceMap.put(key, serviceInstances);
        }
        return instanceMap;
    }

    @Deprecated
    private List<ServiceInstance> getServiceInstancesPerServer(String serviceId) {
        List<List<Instance>> groupInstances = new ArrayList<>();
        NacosBatchHelper.set(groupInstances);
        List<ServiceInstance> instances = getServiceInstances(serviceId);
        List<URI> instanceURIs = instances.stream().map(ServiceInstance::getUri).collect(Collectors.toList());
        // 获取每个集群下的某个服务的实例，即每个集群服务仅调用一次
        List<ServiceInstance> serviceInstancePerServer =
                groupInstances.stream()
                        .map(i -> NacosServiceDiscovery.hostToServiceInstanceList(i, serviceId))
                        .map(l -> {
                            ArrayList<ServiceInstance> instances1 = new ArrayList<>(l);
                            instances1.removeIf(i -> !instanceURIs.contains(i.getUri()));
                            if (CollectionUtils.isEmpty(instances1)) {
                                if (CollectionUtils.isEmpty(l)) {
                                    return null;
                                }
                                // return l.get(0); // 以筛掉的服务为准，所以此处不考虑兜底
                                return null;
                            }
                            return instances1.get(0);
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());
        if (switcher.isCallFilterSameServer()) {
            Map<String, ServiceInstance> serviceInstanceMap = new HashMap<>();
            for (ServiceInstance instance : serviceInstancePerServer) {
                serviceInstanceMap.put(instance.getUri().toString(), instance);
            }
            serviceInstancePerServer = new ArrayList<>(serviceInstanceMap.values());
        }
        return serviceInstancePerServer;
    }

    public void broadcast(@Nullable String serviceId, int callTopology, Consumer<ServiceInstance> consumer) {
        broadcast0(serviceId, getServiceInstancesPerServer(serviceId), consumer);
    }

    public void broadcast(@Nullable String serviceId, TopologyData topologyData, Consumer<ServiceInstance> consumer) {
        List<String> serviceNames = new ArrayList<>();
        if (serviceId != null) {
            serviceNames.add(serviceId);
        } else {
            serviceNames.addAll(discoveryClient.getServices());
        }
        for (String serviceName : serviceNames) {
            broadcastDispatch(serviceName, topologyData, consumer);
        }
    }

    private void broadcastDispatch(String serviceId, TopologyData topologyData, Consumer<ServiceInstance> consumer) {

        CallTopology topology = CallTopology.builder(topologyData.getCallTopology());

        Map<String, List<ServiceInstance>> instanceClusters = getServiceInstancesAllCluster(serviceId);

        if (topology.isExcludeSelfCluster()) {
            String clusterIdentifier = topologyData.getClusterIdentifier();
            instanceClusters.remove(clusterIdentifier);
        }

        if (topology.isClusterOne()) {
            Map<String, List<ServiceInstance>> randomCluster = chooseOneCluster(instanceClusters);
            instanceClusters = randomCluster;
        }

        if (topology.isExcludeSelfInstance()) {
            String instanceIdentifier = topologyData.getInstanceIdentifier();
            for (List<ServiceInstance> instanceCluster : instanceClusters.values()) {
                Iterator<ServiceInstance> iterator = instanceCluster.iterator();
                while (iterator.hasNext()) {
                    ServiceInstance instance = iterator.next();
                    String serviceInstanceIdentifier = CenterUtil.generateInstanceIdentifier(instance.getHost(), instance.getPort());
                    if (serviceInstanceIdentifier.equals(instanceIdentifier)) {
                        iterator.remove();
                    }
                }
            }
        }

        if (topology.isInstanceOne()) {
            for (List<ServiceInstance> instances : instanceClusters.values()) {
                if (!CollectionUtils.isEmpty(instances)) {
                    ServiceInstance randomInstance = chooseOneInstance(instances);
                    if (randomInstance != null) {
                        instances.retainAll(Collections.singletonList(randomInstance));
                    }
                }
            }
        }

        List<ServiceInstance> instances = instanceClusters.values().stream().flatMap(Collection::stream).collect(Collectors.toList());
        // 一个服务在多个集群注册，是否过滤掉同一个服务
        if (switcher.isCallFilterSameServer()) {
            Map<String, ServiceInstance> serviceInstanceMap = new HashMap<>();
            for (ServiceInstance instance : instances) {
                serviceInstanceMap.put(instance.getUri().toString(), instance);
            }
            instances = new ArrayList<>(serviceInstanceMap.values());
        }
        broadcast0(serviceId, instances, consumer);
    }

    private void broadcast0(String serviceId, List<ServiceInstance> instances, Consumer<ServiceInstance> consumer) {

        if (CollectionUtils.isEmpty(instances)) {
            LOG.warn("No broadcast instance found for service: " + serviceId);
        }

        for (ServiceInstance instance : instances) {
            try {
                consumer.accept(instance);
            } catch (Throwable e) {
                LOG.error("broadcast failed, instance: " + instance.getUri(), e);
            }
        }
    }

    private <K, V> Map<K, V> chooseOneCluster(Map<K, V> map) {
        if (map == null || map.isEmpty()) {
            return new HashMap<>();
        }
        K k = new ArrayList<>(map.keySet()).get(new Random().nextInt(map.size()));
        Map<K, V> randomOne = new HashMap<>();
        randomOne.put(k, map.get(k));
        return randomOne;
    }

    private <T> T chooseOneInstance(List<T> list) {
        if (list == null || list.isEmpty()) {
            return null;
        }
        T randomOne = list.get(new Random().nextInt(list.size()));
        return randomOne;
    }

}
