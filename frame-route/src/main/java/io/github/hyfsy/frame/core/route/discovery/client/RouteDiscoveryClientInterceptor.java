
package io.github.hyfsy.frame.core.route.discovery.client;

import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.discovery.composite.CompositeDiscoveryClient;

public class RouteDiscoveryClientInterceptor implements BeanPostProcessor {

    @Autowired
    private ObjectProvider<RouteServiceInstanceFilter> serviceInstanceServerFilterObjectProvider;

    @Override
    public Object postProcessBeforeInitialization(Object bean, String beanName) throws BeansException {
        if (bean instanceof DiscoveryClient) {
            if (!(bean instanceof CompositeDiscoveryClient)) {
                RouteServiceInstanceFilter routeServiceInstanceFilter =
                    serviceInstanceServerFilterObjectProvider.getIfAvailable();
                if (routeServiceInstanceFilter != null) {
                    return new RouteDiscoveryClient(routeServiceInstanceFilter, (DiscoveryClient)bean);
                }
            }
        }
        return BeanPostProcessor.super.postProcessBeforeInitialization(bean, beanName);
    }
}
