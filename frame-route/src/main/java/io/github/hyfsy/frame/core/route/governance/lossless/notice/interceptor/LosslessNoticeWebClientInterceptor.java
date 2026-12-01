
package io.github.hyfsy.frame.core.route.governance.lossless.notice.interceptor;

import java.util.List;

import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFilterFunction;
import org.springframework.web.reactive.function.client.ExchangeFunction;

import io.github.hyfsy.frame.core.route.governance.lossless.notice.LosslessNoticeService;

import reactor.core.publisher.Mono;

public class LosslessNoticeWebClientInterceptor implements ExchangeFilterFunction {

    private final LosslessNoticeService losslessNoticeService;

    public LosslessNoticeWebClientInterceptor(LosslessNoticeService losslessNoticeService) {
        this.losslessNoticeService = losslessNoticeService;
    }

    @Override
    public Mono<ClientResponse> filter(ClientRequest request, ExchangeFunction next) {

        losslessNoticeService.notifyEndpoint((k, v) -> request.headers().add(k, v));

        return next.exchange(request).doOnNext(response -> {

            losslessNoticeService.handleTerminatingNotice(k -> {
                List<String> headerValues = response.headers().header(k);
                if (CollectionUtils.isEmpty(headerValues)) {
                    return null;
                }
                return headerValues.get(0);
            });
        });
    }
}
