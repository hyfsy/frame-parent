
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import org.springframework.cloud.gateway.filter.headers.HttpHeadersFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.web.server.ServerWebExchange;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;

/**
 * @deprecated 前端响应会多很多头，暂时废弃，分开处理
 */
@Deprecated
public class LosslessNoticeGatewayInterceptor implements HttpHeadersFilter {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeGatewayInterceptor(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public HttpHeaders filter(HttpHeaders input, ServerWebExchange exchange) {

        // request
        losslessNoticeService.notifyEndpoint(input::add);

        // response
        losslessNoticeService.handleTerminatingNotice(input::getFirst);

        return input;
    }

    @Override
    public boolean supports(Type type) {
        return type.equals(Type.REQUEST) || type.equals(Type.RESPONSE);
    }
}
