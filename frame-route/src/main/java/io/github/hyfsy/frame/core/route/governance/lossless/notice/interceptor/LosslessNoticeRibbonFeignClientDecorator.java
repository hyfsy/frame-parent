
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import org.springframework.cloud.openfeign.ribbon.LoadBalancerFeignClient;

import io.github.hyfsy.frame.core.route.feign.FeignClientDecorator;

import feign.Client;

public class LosslessNoticeRibbonFeignClientDecorator implements FeignClientDecorator {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeRibbonFeignClientDecorator(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public Client decorate(Client delegate) {
        if (delegate instanceof LoadBalancerFeignClient) {
            return new LosslessNoticeFeignClient(delegate, losslessNoticeService);
        }
        return delegate;
    }
}
