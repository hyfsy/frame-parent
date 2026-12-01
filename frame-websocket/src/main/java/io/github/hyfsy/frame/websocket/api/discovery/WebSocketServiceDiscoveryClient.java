
package io.github.hyfsy.frame.websocket.api.discovery;

import java.net.URI;

import org.springframework.http.HttpHeaders;
import org.springframework.lang.Nullable;

public interface WebSocketServiceDiscoveryClient {

    URI findWebSocketService(URI uri, HttpHeaders headers, String serviceId, @Nullable String serviceEndpoint);

}
