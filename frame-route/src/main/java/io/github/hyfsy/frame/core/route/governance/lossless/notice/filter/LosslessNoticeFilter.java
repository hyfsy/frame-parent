
package io.github.hyfsy.frame.core.route.governance.lossless.notice.filter;

import java.io.IOException;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import io.github.hyfsy.frame.core.route.governance.lossless.warmup.LosslessWarmupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;

import io.github.hyfsy.frame.core.route.governance.lossless.grace.GraceShutdownService;
import io.github.hyfsy.frame.core.route.spring.RequestReferenceFixedOrderedFilter;

public class LosslessNoticeFilter extends RequestReferenceFixedOrderedFilter {

    @Autowired
    private LosslessWarmupService losslessWarmupService;
    @Autowired
    private LosslessNoticeService losslessNoticeService;
    @Autowired
    private GraceShutdownService  graceShutdownService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
        throws ServletException, IOException {

        losslessWarmupService.markStartWarmup();

        losslessNoticeService.handleEndpointNotice(request::getHeader, () -> {
            // request.getRemoteHost() + ":" + request.getRemotePort() ?
            return request.getRemoteAddr() + ":" + request.getServerPort(); // 兜底的特殊情况可能是正确的，一般都不正确
        });

        // 在请求处理前添加，避免响应写完后，无法添加头的逻辑
        losslessNoticeService.notifyTerminating(response::addHeader);

        graceShutdownService.increaseRequestCount();

        try {
            HttpServletRequest newRequest =
                wrapRequest(request, new LosslessNoticeHttpServletRequest(request, graceShutdownService));
            chain.doFilter(newRequest, response);
        } finally {
            graceShutdownService.decreaseRequestCount();
        }
    }

    @Override
    public int getOrder() {
        return Ordered.HIGHEST_PRECEDENCE + 100; // 在请求后最早执行，确保请求计数准确
    }

    private static class LosslessNoticeHttpServletRequest extends HttpServletRequestWrapper {

        private final GraceShutdownService graceShutdownService;

        public LosslessNoticeHttpServletRequest(HttpServletRequest request, GraceShutdownService graceShutdownService) {
            super(request);
            this.graceShutdownService = graceShutdownService;
        }

        @Override
        public AsyncContext startAsync() throws IllegalStateException {
            AsyncContext asyncContext = super.startAsync();
            graceShutdownService.increaseRequestCount();
            asyncContext.addListener(new AsyncListener() {
                @Override
                public void onComplete(AsyncEvent event) throws IOException {
                    graceShutdownService.decreaseRequestCount();
                }

                @Override
                public void onTimeout(AsyncEvent event) throws IOException {

                }

                @Override
                public void onError(AsyncEvent event) throws IOException {

                }

                @Override
                public void onStartAsync(AsyncEvent event) throws IOException {

                }
            });
            return asyncContext;
        }
    }
}
