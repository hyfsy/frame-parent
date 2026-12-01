
package io.github.hyfsy.frame.websocket.api.discovery;

import org.springframework.http.HttpHeaders;

import java.net.URI;

public interface WebSocketServiceDiscovery {

    URI findWebSocketService(URI uri, HttpHeaders headers, String serviceId, String serviceEndpoint);

}
