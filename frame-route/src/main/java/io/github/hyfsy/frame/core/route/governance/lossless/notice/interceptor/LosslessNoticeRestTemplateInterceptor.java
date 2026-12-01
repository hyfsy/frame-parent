
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import java.io.IOException;

import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;

public class LosslessNoticeRestTemplateInterceptor implements ClientHttpRequestInterceptor {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeRestTemplateInterceptor(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
        throws IOException {

        losslessNoticeService.notifyEndpoint((k, v) -> request.getHeaders().add(k, v));

        ClientHttpResponse response = execution.execute(request, body);

        losslessNoticeService.handleTerminatingNotice(k -> response.getHeaders().getFirst(k));

        return response;
    }
}
