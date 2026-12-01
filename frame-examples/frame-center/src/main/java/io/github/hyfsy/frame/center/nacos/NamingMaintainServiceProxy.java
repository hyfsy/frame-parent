
package io.github.hyfsy.frame.center.nacos;

import java.util.List;
import java.util.Map;

import com.alibaba.nacos.api.exception.NacosException;
import com.alibaba.nacos.api.naming.NamingMaintainService;
import com.alibaba.nacos.api.naming.pojo.Instance;
import com.alibaba.nacos.api.naming.pojo.Service;
import com.alibaba.nacos.api.selector.AbstractSelector;

public class NamingMaintainServiceProxy implements NamingMaintainService, NacosBatchOperator<NamingMaintainService> {

    private final List<NamingMaintainService> namingMaintainServices;

    public NamingMaintainServiceProxy(List<NamingMaintainService> namingMaintainServices) {
        if (namingMaintainServices == null || namingMaintainServices.isEmpty()) {
            throw new IllegalArgumentException("namingServices must not be empty");
        }
        this.namingMaintainServices = namingMaintainServices;
    }

    @Override
    public void updateInstance(String serviceName, Instance instance) throws NacosException {
        forEach(s -> s.updateInstance(serviceName, instance));
    }

    @Override
    public void updateInstance(String serviceName, String groupName, Instance instance) throws NacosException {
        forEach(s -> s.updateInstance(serviceName, groupName, instance));
    }

    @Override
    public Service queryService(String serviceName) throws NacosException {
        try {
            return forEach(
                    s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s), s.queryService(serviceName)),
                    (s1, s2) -> s1);
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public Service queryService(String serviceName, String groupName) throws NacosException {
        try {
            return forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.queryService(serviceName, groupName)), (s1, s2) -> s1);
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public void createService(String serviceName) throws NacosException {
        forEach(s -> s.createService(serviceName));
    }

    @Override
    public void createService(String serviceName, String groupName) throws NacosException {
        forEach(s -> s.createService(serviceName, groupName));
    }

    @Override
    public void createService(String serviceName, String groupName, float protectThreshold) throws NacosException {
        forEach(s -> s.createService(serviceName, groupName, protectThreshold));
    }

    @Override
    public void createService(String serviceName, String groupName, float protectThreshold, String expression)
            throws NacosException {
        forEach(s -> s.createService(serviceName, groupName, protectThreshold, expression));
    }

    @Override
    public void createService(Service service, AbstractSelector selector) throws NacosException {
        forEach(s -> s.createService(service, selector));
    }

    @Override
    public boolean deleteService(String serviceName) throws NacosException {
        try {
            return forEach(
                    s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s), s.deleteService(serviceName)),
                    (b1, b2) -> b1 && b2);
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public boolean deleteService(String serviceName, String groupName) throws NacosException {
        try {
            return forEach(s -> NacosBatchHelper.putIfAvailable(NacosUtil.getIdentifierByServer(s),
                    s.deleteService(serviceName, groupName)), (b1, b2) -> b1 && b2);
        } finally {
            NacosBatchHelper.remove();
        }
    }

    @Override
    public void updateService(String serviceName, String groupName, float protectThreshold) throws NacosException {
        forEach(s -> s.updateService(serviceName, groupName, protectThreshold));
    }

    @Override
    public void updateService(String serviceName, String groupName, float protectThreshold,
                              Map<String, String> metadata) throws NacosException {
        forEach(s -> s.updateService(serviceName, groupName, protectThreshold, metadata));
    }

    @Override
    public void updateService(Service service, AbstractSelector selector) throws NacosException {
        forEach(s -> s.updateService(service, selector));
    }

    @Override
    public List<NamingMaintainService> list() {
        return namingMaintainServices;
    }
}
