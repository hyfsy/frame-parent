
package io.github.hyfsy.frame.websocket.api.gateway;

import io.github.hyfsy.frame.websocket.api.WebSocketMessageV1;
import org.springframework.http.HttpHeaders;

public interface GatewayWebSocketHeadersFilter {
    void filter(HttpHeaders input, WebSocketMessageV1 message);
}
