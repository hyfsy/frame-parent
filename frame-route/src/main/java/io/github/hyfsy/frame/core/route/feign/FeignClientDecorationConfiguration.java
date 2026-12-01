
package io.github.hyfsy.frame.core.route.feign;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClientConfiguration;
import org.springframework.cloud.openfeign.ribbon.FeignRibbonClientAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import feign.Client;

/**
 * feign仅能拦截请求，不能拦截响应，此处进行扩展
 */
@Configuration
@ConditionalOnClass(Client.class)
public class FeignClientDecorationConfiguration {

    @Configuration

    // 重写一下，防误扫描到该类
    @ConditionalOnClass(value = {Client.class, FeignRibbonClientAutoConfiguration.class})

    @AutoConfigureAfter(FeignRibbonClientAutoConfiguration.class)
    @ConditionalOnBean(Client.class)
    public static class FeignRibbonClientConfiguration {

        @Autowired(required = false)
        private List<FeignClientDecorator> feignClientDecorators = new ArrayList<>();

        @Bean
        @Primary
        public Client interceptorClient(Client delegate) {
            for (FeignClientDecorator decorator : feignClientDecorators) {
                delegate = decorator.decorate(delegate);
            }
            return delegate;
        }
    }

    @Configuration

    // 重写一下，防误扫描到该类
    @ConditionalOnClass(value = {Client.class, LoadBalancerClientConfiguration.class})

    @ConditionalOnBean(Client.class)
    public static class FeignLoadBalancerClientConfiguration {

        @Autowired(required = false)
        private List<FeignClientDecorator> feignClientDecorators = new ArrayList<>();

        @Bean
        @Primary
        public Client interceptorClient(Client delegate) {
            for (FeignClientDecorator decorator : feignClientDecorators) {
                delegate = decorator.decorate(delegate);
            }
            return delegate;
        }
    }

}
