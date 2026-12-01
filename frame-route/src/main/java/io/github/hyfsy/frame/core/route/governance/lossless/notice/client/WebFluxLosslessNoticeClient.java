
package io.github.hyfsy.frame.core.route.governance.lossless.notice.client;

import java.util.List;
import java.util.Map;

import org.springframework.web.reactive.function.client.WebClient;

import io.github.hyfsy.frame.core.route.Loggers;

public class WebFluxLosslessNoticeClient implements LosslessNoticeClient {

    private final WebClient webClient = WebClient.builder().build();

    @Override
    public boolean goAway(String url, Map<String, List<String>> headers) {
        Boolean success =
            webClient.post().uri(url).headers(hs -> headers.forEach(hs::addAll)).exchange().map(response -> {
                if (response.statusCode().isError()) {
                    Loggers.ROUTE.error("Failed to notify go away, url: {}, response: {}", url, response);
                    return false;
                }
                return true;
            }).block();
        return success != null && success;
    }
}
