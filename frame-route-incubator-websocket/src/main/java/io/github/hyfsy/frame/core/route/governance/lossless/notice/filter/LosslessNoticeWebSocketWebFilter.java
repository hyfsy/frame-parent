
package io.github.hyfsy.frame.core.route.governance.lossless.notice.filter;

import java.net.InetSocketAddress;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.GraceShutdownService;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.governance.lossless.warmup.LosslessWarmupService;
import org.springframework.beans.factory.annotation.Autowired;

import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebRequest;
import io.github.hyfsy.frame.websocket.api.reactor.WebSocketWebFilter;

import reactor.core.publisher.Mono;

public class LosslessNoticeWebSocketWebFilter implements WebSocketWebFilter {

    @Autowired
    private LosslessWarmupService losslessWarmupService;
    @Autowired
    private LosslessNoticeService losslessNoticeService;
    @Autowired
    private GraceShutdownService  graceShutdownService;

    @Override
    public Mono<Void> filter(WebSocketWebRequest request, WebSocketFilterChain chain) {

        losslessWarmupService.markStartWarmup();

        losslessNoticeService.handleEndpointNotice(k -> request.getMessage().getHeaders().get(k), () -> {
            InetSocketAddress remoteAddress = request.getSession().getRawSession().getHandshakeInfo().getRemoteAddress();
            if (remoteAddress == null) {
                return null;
            }
            String host = remoteAddress.getHostString();
            int port = remoteAddress.getPort();
            return host + ":" + port;
        });

        // 发送消息时不会添加，用拦截器处理
        // // 防止此时服务状态已为终止状态，但请求出错的情况，在前面写上
        // losslessNoticeService.notifyTerminating((k, v) -> message.getHeaders().put(k, v));

        graceShutdownService.increaseRequestCount();
        return chain.filter(request).doFinally(s -> graceShutdownService.decreaseRequestCount());
    }
}
