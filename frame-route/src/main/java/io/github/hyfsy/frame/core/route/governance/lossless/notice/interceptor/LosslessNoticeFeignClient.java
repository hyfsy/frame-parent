
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;
import org.springframework.util.CollectionUtils;

import feign.Client;
import feign.Request;
import feign.Response;

public class LosslessNoticeFeignClient implements Client {

    private final Client                delegate;
    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeFeignClient(Client delegate, LosslessNoticeService losslessNoticeService) {
        this.delegate = delegate;
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public Response execute(Request request, Request.Options options) throws IOException {

        // TODO 用interceptor
        Map<String, Collection<String>> headers = new HashMap<>(request.headers());
        losslessNoticeService.notifyEndpoint((k, v) -> headers.put(k, Collections.singletonList(v)));
        Request newRequest = Request.create(request.httpMethod(), request.url(), headers, request.requestBody());

        // TODO 这个是否还要处理：ConnectionUtil.rstHandle
        Response response = delegate.execute(newRequest, options);

        losslessNoticeService.handleTerminatingNotice(k -> {

            Collection<String> headerValues = response.headers().get(k);
            if (CollectionUtils.isEmpty(headerValues)) {
                return null;
            }
            return headerValues.iterator().next();
        });

        return response;
    }
}
