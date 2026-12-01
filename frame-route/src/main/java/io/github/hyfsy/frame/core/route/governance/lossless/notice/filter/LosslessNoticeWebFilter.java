
package io.github.hyfsy.frame.core.route.governance.lossless.notice.filter;

import java.net.InetSocketAddress;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.governance.lossless.warmup.LosslessWarmupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.GraceShutdownService;

import reactor.core.publisher.Mono;

public class LosslessNoticeWebFilter implements WebFilter {

    @Autowired
    private LosslessWarmupService losslessWarmupService;
    @Autowired
    private LosslessNoticeService losslessNoticeService;
    @Autowired
    private GraceShutdownService  graceShutdownService;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        losslessWarmupService.markStartWarmup();

        losslessNoticeService.handleEndpointNotice(k -> exchange.getRequest().getHeaders().getFirst(k), () -> {
            InetSocketAddress remoteAddress = exchange.getRequest().getRemoteAddress();
            if (remoteAddress == null) {
                return null;
            }
            String host = remoteAddress.getHostString();
            int port = remoteAddress.getPort();
            return host + ":" + port;
        });

        // 在请求处理前添加，避免响应写完后，无法添加头的逻辑
        losslessNoticeService.notifyTerminating((k, v) -> exchange.getResponse().getHeaders().add(k, v));

        graceShutdownService.increaseRequestCount();

        return chain.filter(exchange).doFinally(e -> {
            graceShutdownService.decreaseRequestCount();
        });
    }
}
