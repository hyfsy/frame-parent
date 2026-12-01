
package io.github.hyfsy.frame.core.route.governance.lossless.notice.updater;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.ServerUpdater;
import org.springframework.beans.BeansException;
import org.springframework.cache.Cache;
import org.springframework.cloud.loadbalancer.cache.LoadBalancerCacheManager;
import org.springframework.cloud.loadbalancer.core.CachingServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

public class LoadbalancerServerUpdater implements ServerUpdater, ApplicationContextAware {

    private final LoadBalancerClientFactory loadBalancerClientFactory;
    private ApplicationContext context;

    public LoadbalancerServerUpdater(LoadBalancerClientFactory loadBalancerClientFactory) {
        this.loadBalancerClientFactory = loadBalancerClientFactory;
    }

    @Override
    public void update(String serviceId) {
        LoadBalancerCacheManager loadBalancerCacheManager =
            context.getBeanProvider(LoadBalancerCacheManager.class).getIfAvailable();
        if (loadBalancerCacheManager != null) {
            Cache cache =
                loadBalancerCacheManager.getCache(CachingServiceInstanceListSupplier.SERVICE_INSTANCE_CACHE_NAME);
            if (cache != null) {
                // TODO 是否考虑evict?
                // 使用填充方式，非驱逐，正常情况来说走到这说明该服务在注册中心上已经取消注册
                ServiceInstanceListSupplier serviceInstanceListSupplier = loadBalancerClientFactory
                    .getLazyProvider(serviceId, ServiceInstanceListSupplier.class).getIfAvailable();
                if (serviceInstanceListSupplier != null) {
                    serviceInstanceListSupplier.get().doOnNext(s -> cache.put(serviceId, s)).subscribe();
                }
            }
        }
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.context = applicationContext;
    }
}
