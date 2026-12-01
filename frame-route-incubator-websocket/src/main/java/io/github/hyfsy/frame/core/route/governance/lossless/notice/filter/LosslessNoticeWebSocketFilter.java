
package io.github.hyfsy.frame.core.route.governance.lossless.notice.filter;

import java.net.InetSocketAddress;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.GraceShutdownService;
import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.governance.lossless.warmup.LosslessWarmupService;
import org.springframework.beans.factory.annotation.Autowired;

import io.github.hyfsy.frame.websocket.api.mvc.WebSocketRequest;
import io.github.hyfsy.frame.websocket.api.mvc.WebSocketFilter;

public class LosslessNoticeWebSocketFilter implements WebSocketFilter {

    @Autowired
    private LosslessWarmupService losslessWarmupService;
    @Autowired
    private LosslessNoticeService losslessNoticeService;
    @Autowired
    private GraceShutdownService  graceShutdownService;

    @Override
    public void filter(WebSocketRequest request, WebSocketFilterChain chain)
        throws Exception {

        losslessWarmupService.markStartWarmup();

        losslessNoticeService.handleEndpointNotice(k -> request.getMessage().getHeaders().get(k), () -> {
            InetSocketAddress remoteAddress = request.getSession().getRawSession().getRemoteAddress();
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
        try {
            chain.doFilter(request);
        } finally {
            graceShutdownService.decreaseRequestCount();
        }
    }
}
