
package io.github.hyfsy.frame.center.nacos;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingService;
import com.alibaba.nacos.api.naming.listener.EventListener;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.ListView;
import com.alibaba.nacos.api.naming.pojo.ServiceInfo;
import com.alibaba.nacos.api.selector.AbstractSelector;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class NamingServiceProxy implements NamingService, NacosBatchOperator<NamingService> {

    private final List<NamingService> namingServices;

    public NamingServiceProxy(List<NamingService> namingServices) {
        if (namingServices == null || namingServices.isEmpty()) {
            throw new IllegalArgumentException("namingServices must not be empty");
        }
        this.namingServices = namingServices;
    }

    @Override
    public void registerInstance(String serviceName, String ip, int port) throws NacosException {
        forEach(s -> s.registerInstance(serviceName, ip, port));
    }

    @Override
    public void registerInstance(String serviceName, String groupName, String ip, int port) throws NacosException {
        forEach(s -> s.registerInstance(serviceName, groupName, ip, port));
    }

    @Override
    public void registerInstance(String serviceName, String ip, int port, String clusterName) throws NacosException {
        forEach(s -> s.registerInstance(serviceName, ip, port, clusterName));
    }

    @Override
    public void registerInstance(String serviceName, String groupName, String ip, int port, String clusterName)
            throws NacosException {
        forEach(s -> s.registerInstance(serviceName, groupName, ip, port, clusterName));
    }

    @Override
    public void registerInstance(String serviceName, Instance instance) throws NacosException {
        forEach(s -> s.registerInstance(serviceName, instance));
    }

    @Override
    public void registerInstance(String serviceName, String groupName, Instance instance) throws NacosException {
        forEach(s -> s.registerInstance(serviceName, groupName, instance));
    }

    @Override
    public void deregisterInstance(String serviceName, String ip, int port) throws NacosException {
        forEach(s -> s.deregisterInstance(serviceName, ip, port));
    }

    @Override
    public void deregisterInstance(String serviceName, String groupName, String ip, int port) throws NacosException {
        forEach(s -> s.deregisterInstance(serviceName, groupName, ip, port));
    }

    @Override
    public void deregisterInstance(String serviceName, String ip, int port, String clusterName) throws NacosException {
        forEach(s -> s.deregisterInstance(serviceName, ip, port, clusterName));
    }

    @Override
    public void deregisterInstance(String serviceName, String groupName, String ip, int port, String clusterName)
            throws NacosException {
        forEach(s -> s.deregisterInstance(serviceName, groupName, ip, port, clusterName));
    }

    @Override
    public void deregisterInstance(String serviceName, Instance instance) throws NacosException {
        forEach(s -> s.deregisterInstance(serviceName, instance));
    }

    @Override
    public void deregisterInstance(String serviceName, String groupName, Instance instance) throws NacosException {
        forEach(s -> s.deregisterInstance(serviceName, groupName, instance));
    }

    @Override
    public List<Instance> getAllInstances(String serviceName) throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName) throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName, groupName)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, boolean subscribe) throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName, subscribe)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName, boolean subscribe)
            throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName, groupName, subscribe)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, List<String> clusters) throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName, clusters)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName, List<String> clusters)
            throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName, groupName, clusters)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, List<String> clusters, boolean subscribe)
            throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getAllInstances(serviceName, clusters, subscribe)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> getAllInstances(String serviceName, String groupName, List<String> clusters,
                                          boolean subscribe) throws NacosException {
        try {
            return distinct(
                    forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                            s.getAllInstances(serviceName, groupName, clusters, subscribe)), this::mergeList),
                    Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, boolean healthy) throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.selectInstances(serviceName, healthy)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, String groupName, boolean healthy) throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.selectInstances(serviceName, groupName, healthy)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, boolean healthy, boolean subscribe)
            throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.selectInstances(serviceName, healthy, subscribe)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, String groupName, boolean healthy, boolean subscribe)
            throws NacosException {
        try {
            return distinct(
                    forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                            s.selectInstances(serviceName, groupName, healthy, subscribe)), this::mergeList),
                    Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, List<String> clusters, boolean healthy)
            throws NacosException {
        try {
            return distinct(forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.selectInstances(serviceName, clusters, healthy)), this::mergeList), Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, String groupName, List<String> clusters, boolean healthy)
            throws NacosException {
        try {
            return distinct(
                    forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                            s.selectInstances(serviceName, groupName, clusters, healthy)), this::mergeList),
                    Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, List<String> clusters, boolean healthy, boolean subscribe)
            throws NacosException {
        try {
            return distinct(
                    forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                            s.selectInstances(serviceName, clusters, healthy, subscribe)), this::mergeList),
                    Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<Instance> selectInstances(String serviceName, String groupName, List<String> clusters, boolean healthy,
                                          boolean subscribe) throws NacosException {
        try {
            return distinct(
                    forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                            s.selectInstances(serviceName, groupName, clusters, healthy, subscribe)), this::mergeList),
                    Instance::toInetAddr);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName) throws NacosException {
        return first().selectOneHealthyInstance(serviceName);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName) throws NacosException {
        return first().selectOneHealthyInstance(serviceName, groupName);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, boolean subscribe) throws NacosException {
        return first().selectOneHealthyInstance(serviceName, subscribe);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName, boolean subscribe)
            throws NacosException {
        return first().selectOneHealthyInstance(serviceName, groupName, subscribe);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, List<String> clusters) throws NacosException {
        return first().selectOneHealthyInstance(serviceName, clusters);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName, List<String> clusters)
            throws NacosException {
        return first().selectOneHealthyInstance(serviceName, groupName, clusters);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, List<String> clusters, boolean subscribe)
            throws NacosException {
        return first().selectOneHealthyInstance(serviceName, clusters, subscribe);
    }

    @Override
    public Instance selectOneHealthyInstance(String serviceName, String groupName, List<String> clusters,
                                             boolean subscribe) throws NacosException {
        return first().selectOneHealthyInstance(serviceName, groupName, clusters, subscribe);
    }

    @Override
    public void subscribe(String serviceName, EventListener listener) throws NacosException {
        forEach(s -> s.subscribe(serviceName, listener));
    }

    @Override
    public void subscribe(String serviceName, String groupName, EventListener listener) throws NacosException {
        forEach(s -> s.subscribe(serviceName, groupName, listener));
    }

    @Override
    public void subscribe(String serviceName, List<String> clusters, EventListener listener) throws NacosException {
        forEach(s -> s.subscribe(serviceName, clusters, listener));
    }

    @Override
    public void subscribe(String serviceName, String groupName, List<String> clusters, EventListener listener)
            throws NacosException {
        forEach(s -> s.subscribe(serviceName, groupName, clusters, listener));
    }

    @Override
    public void unsubscribe(String serviceName, EventListener listener) throws NacosException {
        forEach(s -> s.unsubscribe(serviceName, listener));
    }

    @Override
    public void unsubscribe(String serviceName, String groupName, EventListener listener) throws NacosException {
        forEach(s -> s.unsubscribe(serviceName, groupName, listener));
    }

    @Override
    public void unsubscribe(String serviceName, List<String> clusters, EventListener listener) throws NacosException {
        forEach(s -> s.unsubscribe(serviceName, clusters, listener));
    }

    @Override
    public void unsubscribe(String serviceName, String groupName, List<String> clusters, EventListener listener)
            throws NacosException {
        forEach(s -> s.unsubscribe(serviceName, groupName, clusters, listener));
    }

    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize) throws NacosException {
        try {
            ListView<String> listView = forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getServicesOfServer(1, Integer.MAX_VALUE)), (l1, l2) -> {
                ListView<String> listViews = new ListView<>();
                listViews.setCount(l1.getCount());
                listViews.setData(mergeList(l1.getData(), l2.getData()));
                return listViews;
            });
            return handleListView(listView, pageNo, pageSize);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize, String groupName) throws NacosException {
        try {
            ListView<String> listView = forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getServicesOfServer(1, Integer.MAX_VALUE, groupName)), (l1, l2) -> {
                ListView<String> listViews = new ListView<>();
                listViews.setCount(l1.getCount());
                listViews.setData(mergeList(l1.getData(), l2.getData()));
                return listViews;
            });
            return handleListView(listView, pageNo, pageSize);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize, AbstractSelector selector)
            throws NacosException {
        try {
            ListView<String> listView = forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getServicesOfServer(1, Integer.MAX_VALUE, selector)), (l1, l2) -> {
                ListView<String> listViews = new ListView<>();
                listViews.setCount(l1.getCount());
                listViews.setData(mergeList(l1.getData(), l2.getData()));
                return listViews;
            });
            return handleListView(listView, pageNo, pageSize);

        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public ListView<String> getServicesOfServer(int pageNo, int pageSize, String groupName, AbstractSelector selector)
            throws NacosException {
        try {
            ListView<String> listView = forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.getServicesOfServer(1, Integer.MAX_VALUE, groupName, selector)), (l1, l2) -> {
                ListView<String> listViews = new ListView<>();
                listViews.setCount(l1.getCount());
                listViews.setData(mergeList(l1.getData(), l2.getData()));
                return listViews;
            });
            return handleListView(listView, pageNo, pageSize);
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<ServiceInfo> getSubscribeServices() throws NacosException {
        try {
            return distinct(forEach(
                    s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s), s.getSubscribeServices()),
                    this::mergeList), ServiceInfo::getName);
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public String getServerStatus() {
        try {
            return forEach(
                    s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s), s.getServerStatus()),
                    (l1, l2) -> {
                        if ("DOWN".equals(l1) || "DOWN".equals(l2)) {
                            return "DOWN";
                        }
                        return "UP";
                    });
        } catch (NacosException e) {
            return "DOWN";
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public List<NamingService> list() {
        return namingServices;
    }

    private ListView<String> handleListView(ListView<String> listView, int pageNo, int pageSize) {
        List<String> services = distinct(listView.getData(), Function.identity());
        services.sort(String::compareTo);
        int count = services.size();
        int start = (pageNo - 1) * pageSize;
        int end = Math.min(start + pageSize, services.size());
        services = services.subList(start, end);
        listView.setData(services);
        listView.setCount(count);
        return listView;
    }

    private <T> List<T> mergeList(List<T> list1, List<T> list2) {
        List<T> list = new ArrayList<>();
        list.addAll(list1);
        list.addAll(list2);
        return list;
    }

}