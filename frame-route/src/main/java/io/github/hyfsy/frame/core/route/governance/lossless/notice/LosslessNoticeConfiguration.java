
package io.github.hyfsy.frame.core.route.governance.lossless.notice;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.client.WebFluxLosslessNoticeClient;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.client.WebMvcLosslessNoticeClient;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.filter.LosslessNoticeFilter;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.filter.LosslessNoticeWebFilter;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.updater.LoadbalancerServerUpdater;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.updater.RibbonServerUpdater;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.client.ConditionalOnDiscoveryEnabled;
import org.springframework.cloud.gateway.filter.headers.HttpHeadersFilter;
import org.springframework.cloud.loadbalancer.core.ServiceInstanceListSupplier;
import org.springframework.cloud.loadbalancer.support.LoadBalancerClientFactory;
import org.springframework.cloud.netflix.ribbon.SpringClientFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor.*;
import com.netflix.loadbalancer.ILoadBalancer;

import feign.Client;

@Configuration
public class LosslessNoticeConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public LosslessNoticeService losslessNoticeService() {
        return new LosslessNoticeService();
    }

    @Order(Ordered.HIGHEST_PRECEDENCE + 1000) // 较高优先级
    @Bean
    @ConditionalOnMissingBean
    public LosslessNoticeServerPredicate losslessNoticeServerPredicate(LosslessNoticeService losslessNoticeService) {
        return new LosslessNoticeServerPredicate(losslessNoticeService);
    }

    @Configuration
    @ConditionalOnClass(WebMvcConfigurer.class)
    public static class WebMvcLosslessNoticeConfiguration {

        // @ConditionalOnClass(WebMvcConfigurer.class) 直接写类的方法上会在加载该自动配置类时抛出 java.lang.ArrayStoreException:
        // sun.reflect.annotation.TypeNotPresentExceptionProxy
        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeRestTemplateInterceptor
            losslessNoticeRestTemplateInterceptor(LosslessNoticeService losslessNoticeService) {
            return new LosslessNoticeRestTemplateInterceptor(losslessNoticeService);
        }

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeFilter losslessNoticeFilter() {
            return new LosslessNoticeFilter();
        }

        @Bean
        @ConditionalOnMissingBean
        public WebMvcLosslessNoticeClient webMvcLosslessNoticeClient() {
            return new WebMvcLosslessNoticeClient();
        }

    }

    @Configuration
    @ConditionalOnClass(WebFluxConfigurer.class)
    public static class WebFluxLosslessNoticeConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeWebClientInterceptor
            losslessNoticeWebClientInterceptor(LosslessNoticeService losslessNoticeService) {
            return new LosslessNoticeWebClientInterceptor(losslessNoticeService);
        }

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeWebFilter losslessNoticeWebFilter() {
            return new LosslessNoticeWebFilter();
        }

        @Bean
        @ConditionalOnMissingBean
        public WebFluxLosslessNoticeClient webFluxLosslessNoticeClient() {
            return new WebFluxLosslessNoticeClient();
        }

    }

    @Configuration
    @ConditionalOnClass(HttpHeadersFilter.class)
    public static class GatewayLosslessNoticeConfiguration {

        // @Bean
        // @ConditionalOnMissingBean
        // public LosslessNoticeGatewayInterceptor
        // losslessNoticeGatewayInterceptor(LosslessNoticeService losslessNoticeService) {
        // return new LosslessNoticeGatewayInterceptor(losslessNoticeService);
        // }

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeRequestGatewayInterceptor
            losslessNoticeRequestGatewayInterceptor(LosslessNoticeService losslessNoticeService) {
            return new LosslessNoticeRequestGatewayInterceptor(losslessNoticeService);
        }

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeResponseGatewayInterceptor
            losslessNoticeResponseGatewayInterceptor(LosslessNoticeService losslessNoticeService) {
            return new LosslessNoticeResponseGatewayInterceptor(losslessNoticeService);
        }

    }

    @Configuration
    @ConditionalOnClass(value = {Client.class, ILoadBalancer.class})
    public static class FeignRibbonLosslessNoticeConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeRibbonFeignClientDecorator
            losslessNoticeRibbonFeignClientDecorator(LosslessNoticeService losslessNoticeService) {
            return new LosslessNoticeRibbonFeignClientDecorator(losslessNoticeService);
        }

    }

    @Configuration
    @ConditionalOnClass(value = {Client.class, ServiceInstanceListSupplier.class})
    public static class FeignLoadBalancerLosslessNoticeConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LosslessNoticeLoadbalancerFeignClientDecorator
            losslessNoticeLoadbalancerFeignClientDecorator(LosslessNoticeService losslessNoticeService) {
            return new LosslessNoticeLoadbalancerFeignClientDecorator(losslessNoticeService);
        }

    }

    // TODO WS Configuration

    @Configuration
    @ConditionalOnClass(value = {SpringClientFactory.class, ILoadBalancer.class})
    public static class RibbonLosslessNoticeUpdateConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public RibbonServerUpdater ribbonServerUpdater(SpringClientFactory springClientFactory) {
            return new RibbonServerUpdater(springClientFactory);
        }

    }

    @Configuration
    @ConditionalOnProperty(value = "spring.cloud.loadbalancer.enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnClass(ServiceInstanceListSupplier.class)
    @ConditionalOnMissingClass("com.netflix.loadbalancer.Server")
    @ConditionalOnDiscoveryEnabled
    public static class LoadBalancerLosslessNoticeUpdateConfiguration {

        @Bean
        @ConditionalOnMissingBean
        public LoadbalancerServerUpdater
            loadbalancerServerUpdater(LoadBalancerClientFactory loadBalancerClientFactory) {
            return new LoadbalancerServerUpdater(loadBalancerClientFactory);
        }

    }
}
