
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import org.springframework.cloud.gateway.filter.headers.HttpHeadersFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ServerWebExchange;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;

public class LosslessNoticeRequestGatewayInterceptor implements HttpHeadersFilter {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeRequestGatewayInterceptor(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public HttpHeaders filter(HttpHeaders input, ServerWebExchange exchange) {

        // request
        losslessNoticeService.notifyEndpoint(input::add);

        return input;
    }

    @Override
    public boolean supports(Type type) {
        return type.equals(Type.REQUEST);
    }
}
