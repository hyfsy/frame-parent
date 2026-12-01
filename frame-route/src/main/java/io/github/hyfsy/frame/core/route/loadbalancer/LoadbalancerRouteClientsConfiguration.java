
package io.github.hyfsy.frame.core.route.loadbalancer;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.cloud.client.ConditionalOnBlockingDiscoveryEnabled;
import org.springframework.cloud.client.ConditionalOnDiscoveryEnabled;
import org.springframework.cloud.client.ConditionalOnReactiveDiscoveryEnabled;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClientConfiguration;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import io.github.hyfsy.frame.core.route.discovery.client.RouteServiceInstanceFilter;

@Configuration
@ConditionalOnDiscoveryEnabled
@ConditionalOnClass(LoadBalancerClientConfiguration.class) // 低版本spring默认不引入loadbalancer包
@AutoConfigureBefore(LoadBalancerClientConfiguration.class)
public class LoadbalancerRouteClientsConfiguration {

    @Configuration

    // 重写一下，防误扫描到该类
    @ConditionalOnClass(ServiceInstanceListSupplier.class)
    @ConditionalOnMissingClass("com.netflix.loadbalancer.Server")

    @ConditionalOnReactiveDiscoveryEnabled
    @Order(1000)
    public static class ReactiveSupportGovernanceConfiguration {
        @Autowired(required = false)
        private List<ServiceInstanceListSupplierWrapper> wrappers = Collections.emptyList();

        @Bean
        @ConditionalOnMissingBean
        public ServiceInstanceListSupplier governanceServiceInstanceListSupplier(
            RouteServiceInstanceFilter routeServiceInstanceFilter, ConfigurableApplicationContext context) {
            ServiceInstanceListSupplier supplier =
                ServiceInstanceListSupplier.builder().withDiscoveryClient().withCaching().build(context);
            for (ServiceInstanceListSupplierWrapper wrapper : wrappers) {
                supplier = wrapper.apply(supplier);
            }
            return new GovernanceServiceInstanceListSupplier(routeServiceInstanceFilter, supplier);
        }
    }

    @Configuration

    // 重写一下，防误扫描到该类
    @ConditionalOnClass(ServiceInstanceListSupplier.class)
    @ConditionalOnMissingClass("com.netflix.loadbalancer.Server")

    @ConditionalOnBlockingDiscoveryEnabled
    @Order(1000 + 1)
    public static class BlockingSupportGovernanceConfiguration {
        @Autowired(required = false)
        private List<ServiceInstanceListSupplierWrapper> wrappers = Collections.emptyList();

        @Bean
        @ConditionalOnMissingBean
        public ServiceInstanceListSupplier governanceServiceInstanceListSupplier(
            RouteServiceInstanceFilter routeServiceInstanceFilter, ConfigurableApplicationContext context) {
            ServiceInstanceListSupplier supplier =
                ServiceInstanceListSupplier.builder().withBlockingDiscoveryClient().withCaching().build(context);
            for (ServiceInstanceListSupplierWrapper wrapper : wrappers) {
                supplier = wrapper.apply(supplier);
            }
            return new GovernanceServiceInstanceListSupplier(routeServiceInstanceFilter, supplier);
        }
    }
}
