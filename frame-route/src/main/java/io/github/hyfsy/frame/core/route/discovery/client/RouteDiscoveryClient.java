
package io.github.hyfsy.frame.core.route.discovery.client;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import io.github.hyfsy.frame.common.util.ExceptionUtil;

public class RouteDiscoveryClient implements DiscoveryClient {

    private final RouteServiceInstanceFilter routeServiceInstanceFilter;
    private final DiscoveryClient delegate;

    public RouteDiscoveryClient(RouteServiceInstanceFilter routeServiceInstanceFilter, DiscoveryClient delegate) {
        this.routeServiceInstanceFilter = routeServiceInstanceFilter;
        this.delegate = delegate;
    }

    @Override
    public String description() {
        return delegate.description();
    }

    @Override
    public List<ServiceInstance> getInstances(String serviceId) {
        List<ServiceInstance> instances = delegate.getInstances(serviceId);
        instances = routeServiceInstanceFilter.filter(serviceId, instances);
        return instances;
    }

    @Override
    public List<String> getServices() {
        return delegate.getServices();
    }

    // @Override
    public void probe() {
        // 低版本SpringCloud无此方法
        if (supportProbeMethod()) {
            invokeProbeMethod();
        }
    }

    private boolean probeMethodInitialized;
    private Method probeMethod;

    private boolean supportProbeMethod() {
        if (!probeMethodInitialized) {
            try {
                probeMethod = DiscoveryClient.class.getMethod("probe");
            } catch (NoSuchMethodException ignored) {
            }
            probeMethodInitialized = true;
        }
        return probeMethod != null;
    }

    private void invokeProbeMethod() {
        try {
            // delegate.probe();
            probeMethod.invoke(delegate);
        } catch (IllegalAccessException e) {
            ExceptionUtil.snakyThrow(e);
        } catch (InvocationTargetException e) {
            ExceptionUtil.snakyThrow(e.getTargetException());
        }
    }

    @Override
    public int getOrder() {
        return delegate.getOrder();
    }
}
