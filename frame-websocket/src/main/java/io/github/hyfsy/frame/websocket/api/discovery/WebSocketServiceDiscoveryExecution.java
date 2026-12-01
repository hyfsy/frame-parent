
package io.github.hyfsy.frame.websocket.api.discovery;

import org.springframework.http.HttpHeaders;
import org.springframework.lang.Nullable;

import java.net.URI;

@FunctionalInterface
public interface WebSocketServiceDiscoveryExecution {
    public URI execute(URI uri, HttpHeaders headers, String serviceId, @Nullable String serviceEndpoint);
}
