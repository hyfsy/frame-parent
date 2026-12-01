
package io.github.hyfsy.frame.core.route.governance.lossless.notice.client;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import io.github.hyfsy.frame.core.route.Loggers;

public class WebMvcLosslessNoticeClient implements LosslessNoticeClient {

    private final RestTemplate restTemplate = new RestTemplate();

    @Override
    public boolean goAway(String url, Map<String, List<String>> headers) {
        HttpEntity<?> entity = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
        if (response.getStatusCode().isError()) {
            Loggers.ROUTE.error("Failed to notify go away, url: {}, response: {}", url, response.getBody());
            return false;
        }
        return true;
    }
}
