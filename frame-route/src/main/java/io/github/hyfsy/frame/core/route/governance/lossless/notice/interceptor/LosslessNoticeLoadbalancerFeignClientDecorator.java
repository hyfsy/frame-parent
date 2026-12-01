
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.feign.FeignClientDecorator;

import feign.Client;

public class LosslessNoticeLoadbalancerFeignClientDecorator implements FeignClientDecorator {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeLoadbalancerFeignClientDecorator(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public Client decorate(Client delegate) {
        String name = delegate.getClass().getName();
        // 高版本兼容
        if ("org.springframework.cloud.openfeign.loadbalancer.FeignBlockingLoadBalancerClient".equals(name)
            || "org.springframework.cloud.openfeign.loadbalancer.RetryableFeignBlockingLoadBalancerClient"
                .equals(name)) {
            return new LosslessNoticeFeignClient(delegate, losslessNoticeService);
        }
        return delegate;
    }
}
